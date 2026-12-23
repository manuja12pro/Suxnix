let isCartEmpty = true;

async function addToCart(stockId, qty) {
    try {
        Notiflix.Loading.dots("Wait...", {
            clickToClose: false,
            svgColor: '#118B50'
        });

        const response = await fetch(`api/carts/add-to-cart?sId=${stockId}&qty=${qty}`);
        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                Notiflix.Notify.success(data.message, {
                    position: 'center-top'
                });
                loadCartItems();
            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure("Add to cart process failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    } finally {
        Notiflix.Loading.remove();
    }
}

async function decreaseToCart(stockId) {
    try {
        Notiflix.Loading.pulse("Wait...", {
            clickToClose: false,
            svgColor: '#0284c7'
        });

        const response = await fetch(`api/carts/decrease-to-cart?sId=${stockId}`);
        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                Notiflix.Notify.success(data.message, {
                    position: 'center-top'
                });
                await loadCartItems();
            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure("Decrease to cart process failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    } finally {
        Notiflix.Loading.remove();
    }
}

async function loadCartItems() {
    try {
        Notiflix.Loading.dots("Wait...", {
            clickToClose: false,
            svgColor: '#118B50'
        });

        const response = await fetch("api/carts/all-carts");
        if (response.ok) {
            const data = await response.json();
            if (data.status && data.cartItems && data.cartItems.length > 0) {
                Notiflix.Notify.success(data.message, {
                    position: 'center-top'
                });
                isCartEmpty = false;
                console.log(data);
                renderingMainPanel(data.cartItems);
            } else {
                isCartEmpty = true;
                if (data.message) {
                    Notiflix.Notify.failure(data.message, {position: 'center-top'});
                }
                const cartItemsContainer = document.getElementById("cart-item-container");
                if (cartItemsContainer) {
                    cartItemsContainer.innerHTML = `<tr><td colspan="6" class="text-center">Your cart is empty!</td></tr>`;
                }
                document.getElementById("sub-total").innerHTML = "Rs. 0.00";
                document.getElementById("order-total-amount").innerHTML = "Rs. 0.00";
            }
        } else {
            Notiflix.Notify.failure("Cart items loading failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    } finally {
        Notiflix.Loading.remove();
    }
}

function renderingMainPanel(cartItems) {
    const cartItemsContainer = document.getElementById("cart-item-container");
    if (cartItemsContainer) {
        cartItemsContainer.innerHTML = "";

        let total = 0;
        let totalQty = 0;

        cartItems.forEach((cart) => {
            let itemsTotal = parseFloat(cart.price) * parseInt(cart.qty);
            total += itemsTotal;
            totalQty += parseInt(cart.qty);

            cartItemsContainer.innerHTML += `
                <tr>
                    <td class="product__thumb">
                       <img src="${cart.images[0]}" alt="">
                    </td>
                    <td class="product__name">
                       ${cart.productTitle}
                    </td>
                    <td class="product__price">Rs. ${new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(cart.price)}</td>              
                    <td class="product__quantity">
                        <div class="quickview-cart-plus-minus">
                           <div class="dec qtybutton" onclick="if(${cart.qty} > 1){ 
                               decreaseToCart(${cart.stockId});
                           }">-
                           </div>
                            <input type="text" value="${cart.qty}" readonly>
                            <div class="inc qtybutton" onclick="addToCart(${cart.stockId},1)">+</div>
                        </div>
                    </td>
                    <td class="product__subtotal">Rs. ${new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(cart.price * cart.qty)}</td>
                    <td class="product__remove">
                        <a onclick="removeCartItem(${cart.cartId})">×</a>
                    </td>
                </tr>
            `;
        });
        document.getElementById("sub-total").innerHTML = "Rs. " + new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(total);
        document.getElementById("order-total-amount").innerHTML = "Rs. " + new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(total);
    }
}

async function removeCartItem(cartId) {
    try {
        Notiflix.Loading.dots("Wait...", {
            clickToClose: false,
            svgColor: '#118B50'
        });

        const response = await fetch(`api/carts/remove-cart/${cartId}`, {
            method: "DELETE"
        });
        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                Notiflix.Notify.success(data.message, {
                    position: 'center-top'
                });
                loadCartItems();
            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure("Cart item removing failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    } finally {
        Notiflix.Loading.remove();
    }
}

document.addEventListener("DOMContentLoaded", () => {
    const checkoutBtn = document.getElementById("proceed-to-checkout-btn");
    if (checkoutBtn) {
        checkoutBtn.addEventListener("click", () => {
            if (isCartEmpty) {
                Notiflix.Notify.warning("Please add items to your cart before checking out!", {
                    position: 'center-top'
                });
            } else {
                window.location.href = "checkout.html";
            }
        });
    }
});