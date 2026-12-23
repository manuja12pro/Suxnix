window.addEventListener("load", async () => {
    Notiflix.Loading.dots("Wait...");

    try {
        const container = document.getElementById("product-container");
        const response = await fetch("api/data/load_products");
        if (response.ok) {
            const data = await response.json();
            console.log(data);
            container.innerHTML = "";
            data.loadProducts.forEach((product) => {
                container.innerHTML += `<div class="col-xl-3">
                    <div class="home-shop-item">
                        <div class="home-shop-thumb">
                            <a href="shop-details.html?productId=${product.productId}">
                                <img src="${product.productImages[0]}" alt="img">
                            </a>
                            <div class="shop-thumb-shape"></div>
                        </div>
                        <div class="home-shop-content">
                            <h4 class="title">
                            <a href="shop-details.html?productId=${product.productId}">${product.productTitle}</a>
                        </h4>
                            <span class="home-shop-price">Rs.${
                    new Intl.NumberFormat("en-US", {
                        minimumFractionDigits: 2,
                    }).format(product.price)
                }</span>
                            <div class="shop-content-bottom">
                                <a onclick="addToCart(${product.stockId},1);" class="cart"><i class="flaticon-shopping-cart-1"></i></a>
                                <a href="shop-details.html?productId=${product.productId}" class="btn btn-two">Buy Now</a>
                            </div>
                        </div>
                    </div>
                </div>`;
            });
        } else {
            Notiflix.Notify.failure("Product data loading failed", {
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
});