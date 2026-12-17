// Checkout: price preview, payment form and receipt. Every price comes from the Java backend.

const PAYMENT_FIELDS = {
  CreditCard: {
    label: "Card Number",
    placeholder: "12 to 19 digits",
    inputMode: "numeric",
    pattern: "\\d{12,19}"
  },
  MobileWallet: {
    label: "Wallet Phone",
    placeholder: "8 to 15 digits",
    inputMode: "tel",
    pattern: "\\+?\\d{8,15}"
  },
  GiftCard: {
    label: "Gift Card Code",
    placeholder: "8 to 20 letters or digits",
    inputMode: "text",
    pattern: "[A-Za-z0-9]{8,20}"
  }
};

const byId = (id) => document.getElementById(id);

// The order that was last priced. Payment sends exactly this order, so the price shown is the price paid.
let pricedOrder = null;
let latestPreview = 0;

document.addEventListener("DOMContentLoaded", () => {
  ["showtimeId", "seatIds", "pricingStrategy"].forEach((id) => {
    byId(id).addEventListener("change", previewPricing);
  });
  document.querySelectorAll("[data-addon]").forEach((addOn) => {
    addOn.addEventListener("change", previewPricing);
  });
  byId("paymentMethod").addEventListener("change", renderPaymentField);
  byId("checkoutForm").addEventListener("submit", submitPayment);

  loadOptions("pricingStrategy", "/api/pricing-strategies", "Choose a pricing strategy");
  loadOptions("paymentMethod", "/api/payment-methods", "Choose a payment method");
});

async function requestJson(url, body) {
  const options = body === undefined ? { cache: "no-store" } : {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body)
  };
  const response = await fetch(url, options);
  const result = await response.json();
  if (!response.ok) {
    throw new Error(result.error || "Request failed.");
  }
  return result;
}

async function loadOptions(selectId, url, prompt) {
  const select = byId(selectId);
  try {
    const items = await requestJson(url);
    select.replaceChildren(new Option(prompt, ""), ...items.map((item) => {
      const option = new Option(item.name, item.key);
      option.title = item.description || "";
      return option;
    }));
  } catch (error) {
    select.replaceChildren(new Option("Unable to load options", ""));
  }
}

function readOrder() {
  return {
    showtimeId: byId("showtimeId").value.trim(),
    seatIds: byId("seatIds").value.split(",").map((id) => id.trim()).filter(Boolean),
    strategyKey: byId("pricingStrategy").value,
    addOnKeys: Array.from(document.querySelectorAll("[data-addon]:checked"), (input) => input.dataset.addon)
  };
}

async function previewPricing() {
  // A slow earlier response must not replace the price of a newer selection.
  const preview = ++latestPreview;
  const order = readOrder();
  const breakdown = byId("pricingBreakdown");

  pricedOrder = null;
  byId("paymentAmount").value = "";
  byId("paymentReceipt").replaceChildren();

  if (!order.showtimeId || !order.seatIds.length || !order.strategyKey) {
    breakdown.replaceChildren(textElement("p", "Please select a showtime, seats and a pricing strategy."));
    return;
  }

  try {
    const quote = await requestJson("/api/pricing/preview", order);
    if (preview !== latestPreview) {
      return;
    }
    pricedOrder = order;
    byId("paymentAmount").value = quote.total.toFixed(2);
    renderBreakdown(quote);
  } catch (error) {
    if (preview === latestPreview) {
      showError(breakdown, error.message);
    }
  }
}

function renderBreakdown(quote) {
  const lines = document.createElement("ul");
  quote.tickets.forEach((ticket) => {
    lines.append(textElement("li",
      `Seat ${ticket.seatId} (${ticket.tier.replaceAll("_", " ").toLowerCase()}): ${formatPrice(ticket.seatPrice)}`));
    ticket.addOns.forEach((addOn) => {
      lines.append(textElement("li", `+ ${addOn.key}: ${formatPrice(addOn.price)}`));
    });
  });
  byId("pricingBreakdown").replaceChildren(
    textElement("h3", "Pricing Breakdown"),
    textElement("p", quote.pricingStrategy),
    lines,
    textElement("h4", `Total: ${formatPrice(quote.total)}`)
  );
}

function renderPaymentField() {
  const field = PAYMENT_FIELDS[byId("paymentMethod").value];
  const container = byId("paymentDetails");
  if (!field) {
    container.replaceChildren();
    return;
  }

  const label = textElement("label", field.label);
  label.htmlFor = "paymentReference";

  const input = document.createElement("input");
  input.type = "text";
  input.id = "paymentReference";
  input.placeholder = field.placeholder;
  input.title = field.placeholder;
  input.inputMode = field.inputMode;
  input.pattern = field.pattern;
  input.required = true;
  input.autocomplete = "off";

  const wrapper = document.createElement("div");
  wrapper.className = "checkout-field";
  wrapper.append(label, input);
  container.replaceChildren(wrapper);
}

async function submitPayment(event) {
  event.preventDefault();

  const receiptContainer = byId("paymentReceipt");
  if (!pricedOrder) {
    showError(receiptContainer, "Please calculate the ticket price before payment.");
    return;
  }

  const order = pricedOrder;
  const seats = { showtimeId: order.showtimeId, sessionId: checkoutSessionId(), seatIds: order.seatIds };
  const button = event.target.querySelector("button[type=submit]");
  button.disabled = true;
  try {
    await requestJson("/api/seats/hold", seats);
    let receipt;
    try {
      receipt = await requestJson("/api/payments/pay", {
        ...order,
        sessionId: seats.sessionId,
        customerName: byId("customerName").value.trim(),
        methodKey: byId("paymentMethod").value,
        paymentReference: byId("paymentReference").value.trim()
      });
    } catch (error) {
      // Free the seats now instead of waiting for the hold to expire.
      await requestJson("/api/seats/release", seats).catch(() => {});
      throw error;
    }
    renderReceipt(receipt);
  } catch (error) {
    showError(receiptContainer, error.message);
  } finally {
    button.disabled = false;
  }
}

function renderReceipt(receipt) {
  const details = document.createElement("ul");
  details.append(...[
    `Booking ID: ${receipt.bookingId}`,
    `Seats: ${receipt.seatIds.join(", ")}`,
    `Transaction ID: ${receipt.transactionId}`,
    `Method: ${receipt.method}`,
    `Amount: ${formatPrice(receipt.amount)}`,
    `Reference: ${receipt.maskedReference}`,
    `Status: ${receipt.status}`
  ].map((line) => textElement("li", line)));
  byId("paymentReceipt").replaceChildren(textElement("h3", "Payment Receipt"), details);
}

// One session per browser tab, so two tabs compete for seats like two customers.
function checkoutSessionId() {
  let id = sessionStorage.getItem("cineverse.checkoutSession");
  if (!id) {
    id = crypto.randomUUID();
    sessionStorage.setItem("cineverse.checkoutSession", id);
  }
  return id;
}

function showError(container, message) {
  const error = textElement("p", message);
  error.className = "checkout-error";
  container.replaceChildren(error);
}

function textElement(tag, text) {
  const element = document.createElement(tag);
  element.textContent = text;
  return element;
}

function formatPrice(value) {
  return `${Number(value).toFixed(2)} EGP`;
}
