
const API_BASE_URL = "/api";

let currentPricingResult = null;

document.addEventListener("DOMContentLoaded", () => {
    loadPricingStrategies();
});

async function loadPricingStrategies() {
    const strategySelect = document.getElementById("pricingStrategy");

    if (!strategySelect) {
        console.error("Pricing strategy selector was not found.");
        return;
    }

    strategySelect.innerHTML = '<option value="">Loading strategies...</option>';

    try {
        const response = await fetch(`${API_BASE_URL}/pricing-strategies`);

        if (!response.ok) {
            throw new Error("Failed to load pricing strategies.");
        }

        const strategies = await response.json();

        strategySelect.innerHTML =
            '<option value="">Choose a pricing strategy</option>';

        strategies.forEach(strategy => {
            const option = document.createElement("option");

            option.value = strategy.key;
            option.textContent = strategy.name;

            strategySelect.appendChild(option);
        });

    } catch (error) {
        console.error("Pricing strategies error:", error);
        strategySelect.innerHTML =
            '<option value="">Unable to load strategies</option>';
    }
}



async function previewPricing() {
    const strategySelect = document.getElementById("pricingStrategy");
    const showtimeInput = document.getElementById("showtimeId");
    const seatInput = document.getElementById("seatIds");
    const previewContainer = document.getElementById("pricingBreakdown");

    if (!strategySelect?.value || !showtimeInput?.value || !seatInput?.value) {
        if (previewContainer) {
            previewContainer.textContent =
                "Please select a pricing strategy, showtime and seats.";
        }
        return;
    }

    const seatIds = seatInput.value
        .split(",")
        .map(id => id.trim())
        .filter(Boolean);

    const addOnKeys = Array.from(
        document.querySelectorAll("[data-addon]:checked")
    ).map(input => input.dataset.addon);

    try {
        const response = await fetch(`${API_BASE_URL}/pricing/preview`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                showtimeId: showtimeInput.value,
                seatIds: seatIds,
                strategyKey: strategySelect.value,
                addOnKeys: addOnKeys
            })
        });

        const result = await response.json();

      if (!response.ok) {
         throw new Error(result.message || "Pricing preview failed.");
}

      currentPricingResult = result;

      renderPricingBreakdown(result);

    } catch (error) {
        console.error("Pricing preview error:", error);

        if (previewContainer) {
            previewContainer.textContent = error.message;
        }
    }
}

function renderPricingBreakdown(result) {
    const container = document.getElementById("pricingBreakdown");
    if (!container) return;

    container.replaceChildren();

    const title = document.createElement("h3");
    title.textContent = "Pricing Breakdown";
    container.appendChild(title);

    function addDetails(data, parent) {
        Object.entries(data).forEach(([key, value]) => {
            const row = document.createElement("div");
            row.className = "pricing-detail";

            if (value !== null && typeof value === "object") {
                const heading = document.createElement("h4");
                heading.textContent = key;
                row.appendChild(heading);

                if (Array.isArray(value)) {
                    value.forEach(item => {
                        if (item && typeof item === "object") {
                            addDetails(item, row);
                        } else {
                            const line = document.createElement("p");
                            line.textContent = String(item);
                            row.appendChild(line);
                        }
                    });
                } else {
                    addDetails(value, row);
                }
            } else {
                row.textContent = `${key}: ${value ?? "-"}`;
            }

            parent.appendChild(row);
        });
    }

    if (result && typeof result === "object") {
        addDetails(result, container);
    }
}

document.addEventListener("DOMContentLoaded", () => {
    const strategySelect = document.getElementById("pricingStrategy");

    strategySelect?.addEventListener("change", previewPricing);
});



async function loadPaymentMethods() {
    const methodSelect = document.getElementById("paymentMethod");

    if (!methodSelect) {
        console.error("Payment method selector was not found.");
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/payment-methods`);

        if (!response.ok) {
            throw new Error("Failed to load payment methods.");
        }

        const methods = await response.json();

        methodSelect.innerHTML =
            '<option value="">Choose payment method</option>';

        methods.forEach(method => {
            const option = document.createElement("option");

            option.value = method.key;
            option.textContent = method.name;

            methodSelect.appendChild(option);
        });

    } catch (error) {
        console.error("Payment methods error:", error);
        methodSelect.innerHTML =
            '<option value="">Unable to load payment methods</option>';
    }
}

function renderPaymentFields() {
    const methodSelect = document.getElementById("paymentMethod");
    const fieldsContainer = document.getElementById("paymentDetails");

    if (!methodSelect || !fieldsContainer) return;

    fieldsContainer.replaceChildren();

    const fields = {
        CreditCard: {
            label: "Card Number",
            name: "cardNumber",
            placeholder: "Enter card number"
        },
        MobileWallet: {
            label: "Wallet Phone / ID",
            name: "walletReference",
            placeholder: "Enter wallet phone or ID"
        },
        GiftCard: {
            label: "Gift Card Code",
            name: "giftCardCode",
            placeholder: "Enter gift card code"
        }
    };

    const selectedField = fields[methodSelect.value];

    if (!selectedField) return;

    const label = document.createElement("label");
    label.htmlFor = selectedField.name;
    label.textContent = selectedField.label;

    const input = document.createElement("input");
    input.type = "text";
    input.id = selectedField.name;
    input.name = selectedField.name;
    input.placeholder = selectedField.placeholder;
    input.required = true;
    input.autocomplete = "off";

    fieldsContainer.append(label, input);
}

document.addEventListener("DOMContentLoaded", () => {
    const methodSelect = document.getElementById("paymentMethod");

    loadPaymentMethods();

    methodSelect?.addEventListener("change", renderPaymentFields);
});



async function submitPayment(event) {
    event.preventDefault();

    const method = document.getElementById("paymentMethod")?.value;
    const customerName = document.getElementById("customerName")?.value.trim();
    const amount = Number(
        document.getElementById("paymentAmount")?.value
    );

    const receiptContainer = document.getElementById("paymentReceipt");

    if (!currentPricingResult) {
      alert("Please calculate the ticket price before payment.");
      return;
}

    if (!document.getElementById("paymentAmount")?.value) {
      alert("Pricing result does not contain a valid total amount.");
      return;
}

    if (!method || !customerName || !Number.isFinite(amount) || amount <= 0) {
        alert("Please complete all payment details.");
        return;
    }

    const referenceInputs = {
        CreditCard: "cardNumber",
        MobileWallet: "walletReference",
        GiftCard: "giftCardCode"
    };

    const referenceInputId = referenceInputs[method];
    const reference = document.getElementById(referenceInputId)?.value.trim();

    if (!reference) {
        alert("Please enter your payment details.");
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/payments/pay`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                methodKey: method,
                amount: amount,
                customerName: customerName,
                paymentReference: reference
            })
        });

        const receipt = await response.json();

        if (!response.ok) {
            throw new Error(receipt.message || "Payment failed.");
        }

        if (receiptContainer) {
            receiptContainer.replaceChildren();

            const title = document.createElement("h3");
            title.textContent = "Payment Receipt";

            const details = [
                `Transaction ID: ${receipt.transactionId}`,
                `Method: ${receipt.method}`,
                `Amount: ${receipt.amount}`,
                `Reference: ${receipt.maskedReference}`,
                `Status: ${receipt.status}`
            ];

            const list = document.createElement("ul");

            details.forEach(detail => {
                const item = document.createElement("li");
                item.textContent = detail;
                list.appendChild(item);
            });

            receiptContainer.append(title, list);
        }

    } catch (error) {
        console.error("Payment error:", error);
        alert(error.message);
    }
}

document.addEventListener("DOMContentLoaded", () => {
    const checkoutForm = document.getElementById("checkoutForm");

    checkoutForm?.addEventListener("submit", submitPayment);
});


document.addEventListener("DOMContentLoaded", () => {
    ["showtimeId", "seatIds"].forEach(id => {
        document.getElementById(id)?.addEventListener("change", previewPricing);
    });

    document.querySelectorAll("[data-addon]").forEach(addon => {
        addon.addEventListener("change", previewPricing);
    });
});

function updatePaymentAmount(amount) {
    const amountInput = document.getElementById("paymentAmount");

    if (!amountInput || !Number.isFinite(Number(amount))) {
        return;
    }

    amountInput.value = Number(amount).toFixed(2);
}

