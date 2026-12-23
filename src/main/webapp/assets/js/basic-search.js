async function basicSearch(event, state) {
    let searchInput = document.getElementById("prod-search");
    let searchResults = document.getElementById("st-product-container");
    const pagination_container = document.getElementById("st-pagination-container");

    if (searchInput && event.code === "Enter" || state) {
        try {
            Notiflix.Loading.dots("Wait...", {
                clickToClose: false,
                svgColor: '#118B50'
            });
            const response = await fetch(`api/data/basic-search?title=${searchInput.value}`);
            if (response.ok) {
                const data = await response.json();
                if (data.status) {
                    searchResults.innerHTML = "";
                    pagination_container.innerHTML = "";
                    const searchData = data.basicSearchData;
                    document.getElementById("all-item-count").innerHTML = searchData.length;

                    searchData.forEach((product) => {
                        searchResults.innerHTML += ` 
  <div class="col-xl-4 col-lg-6 col-md-6">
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
                                    </div>`;

                    });

                } else {
                    document.getElementById("all-item-count").innerHTML = 0;
                    searchResults.innerHTML = `<div class="text-center py-4 text-muted small">NO PRODUCTS FOUND FOR "${searchInput.value}"</div>`;
                }
            } else {
                Notiflix.Notify.failure("Product searching failed!", {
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
}