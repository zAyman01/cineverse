/** Order panel: price type, extras, price breakdown, payment and receipt. The server calculates every price. */
import { api } from "./api.js";
import { byId, create, fillSelect, formatPrice, showError } from "./dom.js";
import { ADD_ONS } from "./labels.js";
import { onSelectionChange, refreshSeats } from "./seatMap.js";

/** What the customer must enter for each payment method. The server checks the value again. */
const PAYMENT_FIELDS = {
  CreditCard: { label: "Card number", hint: "12 to 19 digits", pattern: "\\d{12,19}", inputMode: "numeric" },
  MobileWallet: { label: "Wallet phone number", hint: "8 to 15 digits", pattern: "\\+?\\d{8,15}", inputMode: "tel" },
  GiftCard: {
    label: "Gift card code", hint: "8 to 20 letters or digits", pattern: "[A-Za-z0-9]{8,20}", inputMode: "text",
  },
};

const strategySelect = byId("pricing-strategy");
const methodSelect = byId("payment-method");
const breakdown = byId("price-breakdown");
const payButton = byId("pay-button");
const paymentResult = byId("payment-result");

let strategies = [];
let selection = { showtimeId: "", seatIds: [] };
let latestPreview = 0;
/** The order behind the price on screen. Exactly this order is paid, so the customer pays what they saw. */
let pricedOrder = null;

// ---------- Price ----------

function readOrder() {
  const addOnKeys = [...document.querySelectorAll("#add-on-options :checked")].map((input) => input.value);
  return { ...selection, strategyKey: strategySelect.value, addOnKeys };
}

async function updatePrice() {
  // A slow answer for an older order must not replace the newest price.
  const preview = ++latestPreview;
  const order = readOrder();
  setPricedOrder(null);
  paymentResult.replaceChildren();
  byId("pricing-hint").textContent =
    strategies.find((strategy) => strategy.key === order.strategyKey)?.description ?? "";

  if (order.seatIds.length === 0 || !order.strategyKey) {
    breakdown.replaceChildren();
    return;
  }
  try {
    const quote = await api.previewPrice(order);
    if (preview === latestPreview) {
      setPricedOrder(order, quote.total);
      drawBreakdown(quote);
    }
  } catch (error) {
    if (preview === latestPreview) {
      breakdown.replaceChildren(create("p", { className: "message error" }, error.message));
    }
  }
}

function setPricedOrder(order, total) {
  pricedOrder = order;
  payButton.disabled = order === null;
  payButton.textContent = order ? `Pay ${formatPrice(total)}` : "Choose a seat to continue";
}

function drawBreakdown(quote) {
  const lines = create("dl", { className: "price-lines" });
  const addLine = (label, amount, className = "") => lines.append(
    create("dt", { className }, label), create("dd", { className }, formatPrice(amount)));
  for (const ticket of quote.tickets) {
    addLine(`Seat ${ticket.seatId}`, ticket.seatPrice);
    ticket.addOns.forEach((addOn) => addLine(ADD_ONS[addOn.key], addOn.price));
  }
  addLine("Total", quote.total, "total");
  breakdown.replaceChildren(lines);
}

// ---------- Payment ----------

function updatePaymentField() {
  const field = PAYMENT_FIELDS[methodSelect.value];
  byId("payment-reference-label").textContent = field.label;
  Object.assign(byId("payment-reference"), {
    value: "", placeholder: field.hint, title: field.hint, pattern: field.pattern, inputMode: field.inputMode,
  });
}

async function pay(event) {
  event.preventDefault();
  payButton.disabled = true;
  try {
    const receipt = await api.pay({
      ...pricedOrder,
      customerName: byId("customer-name").value,
      methodKey: methodSelect.value,
      paymentReference: byId("payment-reference").value.trim(),
    });
    // Refresh first, because the changed selection clears the payment result.
    await refreshSeats();
    updatePaymentField();
    drawReceipt(receipt);
  } catch (error) {
    // The server keeps the seats held after a failed payment, so the customer can try again.
    payButton.disabled = pricedOrder === null;
    paymentResult.replaceChildren(create("p", { className: "message error" }, error.message));
  }
}

function drawReceipt(receipt) {
  paymentResult.replaceChildren(create("div", { className: "receipt" },
    create("h3", {}, "Booking confirmed"),
    create("p", {}, `Seats ${receipt.seatIds.join(", ")}`),
    create("p", {}, `${formatPrice(receipt.amount)} paid by ${receipt.method} ${receipt.maskedReference}`),
    create("p", { className: "hint" }, `Booking ${receipt.bookingId}`),
    create("a", { href: "/bookings.html" }, "See it in My Bookings")));
}

// ---------- Start ----------

async function loadChoices() {
  try {
    const [pricingStrategies, paymentMethods] = await Promise.all([api.pricingStrategies(), api.paymentMethods()]);
    strategies = pricingStrategies;
    fillSelect(strategySelect, strategies.map((strategy) => [strategy.key, strategy.name]));
    fillSelect(methodSelect, paymentMethods.map((method) => [method.key, method.name]));
    updatePaymentField();
    updatePrice();
  } catch (error) {
    breakdown.replaceChildren(create("p", { className: "message error" }, error.message));
  }
}

byId("add-on-options").append(...Object.entries(ADD_ONS).map(([key, label]) =>
  create("label", {}, create("input", { type: "checkbox", value: key, onchange: updatePrice }), label)));
strategySelect.addEventListener("change", updatePrice);
methodSelect.addEventListener("change", updatePaymentField);
byId("checkout-form").addEventListener("submit", pay);
onSelectionChange((newSelection) => {
  selection = newSelection;
  updatePrice();
});
loadChoices();
