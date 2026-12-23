async function updateProductView(data) {
    const product_container = document.getElementById("st-product-container");
    const pagination_container = document.getElementById("st-pagination-container");
    product_container.innerHTML = "";
    pagination_container.innerHTML = "";
    data.productList.forEach((product) => {
        product_container.innerHTML += `<div class="col-xl-4 col-lg-6 col-md-6">
                                        <div class="home-shop-item inner-shop-item">
                                            <div class="home-shop-thumb">
                                                <a href="shop-details.html?productId=${product.productId}">
                                                    <img src="${product.productImages[0]}" alt="img">                                                 
                                                </a>
                                            </div>
                                            <div class="home-shop-content">
                                                <div class="shop-item-cat">${product.categoryName}</div>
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
                                    </div>`
    });
}

async function searchProduct(firstResult) {
    Notiflix.Loading.dots("Wait...", {
        clickToClose: false,
        svgColor: '#118B50'
    });

    const price_range_start = $("#slider-range").slider("values", 0);
    const price_range_end = $("#slider-range").slider("values", 1);

    const data = {
        firstResult: firstResult,
        priceStart: price_range_start,
        priceEnd: price_range_end
    };

    const dataJSON = JSON.stringify(data);
    try {
        const response = await fetch("api/data/advanced_search", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: dataJSON
        });

        if (response.ok) {
            const data = await response.json();
            updateProductView(data);
        } else {
            Notiflix.Notify.failure("Product data loading failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    } finally {
        Notiflix.Loading.remove(1000);
    }
}