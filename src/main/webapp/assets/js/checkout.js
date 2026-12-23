window.addEventListener("load", async () => {
    await loadCities();
    await loadCheckoutData();
    await loadBillingDetails();
});

async function loadCities() {
    try {
        const response = await fetch("api/data/cities");
        if (response.ok) {
            const data = await response.json();
            const citySelect = document.getElementById("city-select");
            data.cities.forEach((city) => {
                const option = document.createElement("option");
                option.value = city.id;
                option.innerHTML = city.name;
                citySelect.appendChild(option);
            });
        } else {
            Notiflix.Notify.failure("City loading failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}

async function loadBillingDetails() {
    const citySelect = document.getElementById("city-select");
    const lineOne = document.getElementById("street-address-one");
    const lineTwo = document.getElementById("street-address-two");
    const postalCode = document.getElementById("postal-code");
    const phone = document.getElementById("phone");

    try {
        const response = await fetch("api/checkout/load_billing");
        if (response.ok) {
            if (response.redirected) {
                window.location.href = response.url;
                return;
            }
            const data = await response.json();

            if (data.status) {
                citySelect.value = data.billing.cityId ? data.billing.cityId : 0;
                lineOne.value = data.billing.lineOne ? data.billing.lineOne : "";
                lineTwo.value = data.billing.lineTwo ? data.billing.lineTwo : "";
                postalCode.value = data.billing.postalCode ? data.billing.postalCode : "";
                phone.value = data.billing.mobile ? data.billing.mobile : "";

                citySelect.disabled = true;
                lineOne.disabled = true;
                lineTwo.disabled = true;
                postalCode.disabled = true;
                phone.disabled = true;
            } else {
                citySelect.value = 0;
                lineOne.value = "";
                lineTwo.value = "";
                postalCode.value = "";
                phone.value = "";

                citySelect.disabled = false;
                lineOne.disabled = false;
                lineTwo.disabled = false;
                postalCode.disabled = false;
                phone.disabled = false;
            }
        } else {
            Notiflix.Notify.failure("Data loading failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}

async function loadCheckoutData() {
    try {
        const response = await fetch("api/carts/all-carts");
        if (response.ok) {
            const data = await response.json();
            const items = data.cartItems;

            let total = 0;

            let htmlContent = '<li class="title">Product <span>Subtotal</span></li>';

            for (let i = 0; i < items.length; i++) {

                const item = items[i];
                const itemTotal = item.qty * item.price;

                total = total + itemTotal;

                htmlContent += '<li>' + item.productTitle + ' × ' + item.qty + ' <span>Rs.' + new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(itemTotal) + '</span></li>';
            }

            htmlContent += '<li>Subtotal <span>Rs.' + new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(total) + '</span></li>';
            htmlContent += '<li>Total <span>Rs.' + new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(total) + '</span></li>';

            document.getElementById("order-list").innerHTML = htmlContent;

        } else {
            Notiflix.Notify.failure("Data loading failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}

async function checkOut() {
    const city_select = document.getElementById("city-select");
    const line_one = document.getElementById("street-address-one");
    const line_two = document.getElementById("street-address-two");
    const postal_code = document.getElementById("postal-code");
    const mobile = document.getElementById("phone");

    const checkoutData = {
        citySelect: city_select.value,
        lineOne: line_one.value,
        lineTwo: line_two.value,
        postalCode: postal_code.value,
        mobile: mobile.value
    };

    try {
        const response = await fetch("api/checkout/checkout-process", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(checkoutData)
        });

        const data = await response.json();
        if (data.status) {
            // Take Parameters to Front-end
            data.PayHere.currency = "LKR";
            data.PayHere.amount = String(data.PayHere.amount);
            data.PayHere.iframe = false;

            payhere.startPayment(data.PayHere);
        } else {
            Notiflix.Notify.failure(data.message, {
                position: 'center-top'
            });
        }
    } catch (error) {
        Notiflix.Notify.failure("Something went wrong. Please try again.", {
            position: 'center-top'
        });
    }
}

payhere.onCompleted = function onCompleted(orderId) {
    console.log("Payment completed. OrderID:" + orderId);
    Notiflix.Notify.success("Payment successful! Redirecting...", {
        position: 'center-top'
    });
    setTimeout(() => {
        window.location = 'shop.html';
    }, 1500);
};

payhere.onDismissed = function onDismissed() {
    console.log("Payment dismissed");
};

payhere.onError = function onError(error) {
    console.log("Error:" + error);
};