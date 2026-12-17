// Checkout: price preview, payment form and receipt. Every price comes from the Java backend.
import { api, formatPrice, textElement } from "./api.js";
import { onSelectionChange, refreshSeats } from "./seatMap.js";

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
let selection = { showtimeId: "", seatIds: [] };

onSelectionChange((newSelection) => {
  selection = newSelection;
  byId("checkoutSeats").textContent = `Seats: ${selection.seatIds.join(", ") || "none selected"}`;
  previewPricing();
});

document.addEventListener("DOMContentLoaded", () => {
  byId("pricingStrategy").addEventListener("change", previewPricing);
  document.querySelectorAll("[data-addon]").forEach((addOn) => {
    addOn.addEventListener("change", previewPricing);
  });
  byId("paymentMethod").addEventListener("change", renderPaymentField);
  byId("checkoutForm").addEventListener("submit", submitPayment);

  loadOptions("pricingStrategy", api.pricingStrategies, "Choose a pricing strategy");
  loadOptions("paymentMethod", api.paymentMethods, "Choose a payment method");
});

async function loadOptions(selectId, load, prompt) {
  const select = byId(selectId);
  try {
    const items = await load();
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
    ...selection,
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

  if (!order.seatIds.length || !order.strategyKey) {
    breakdown.replaceChildren(textElement("p", "Hold at least one seat and choose a pricing strategy."));
    return;
  }

  try {
    const quote = await api.previewPrice(order);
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

  const button = event.target.querySelector("button[type=submit]");
  button.disabled = true;
  try {
    // If the payment fails, the server keeps the seats held, so the customer can try again.
    const receipt = await api.pay({
      ...pricedOrder,
      customerName: byId("customerName").value.trim(),
      methodKey: byId("paymentMethod").value,
      paymentReference: byId("paymentReference").value.trim()
    });
    // Refresh first: the changed selection clears the previous receipt.
    await refreshSeats();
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

function showError(container, message) {
  container.replaceChildren(textElement("p", message, "checkout-error"));
}
