let allProducts = [];
let currentPage = 0;

window.addEventListener("load", async () => {
    Notiflix.Loading.dots("Wait...");

    try {
        const response = await fetch("api/data/load_products");
        const data = await response.json();

        allProducts = data.loadProducts || [];
        document.getElementById("all-item-count").innerHTML = data.allProductCount || allProducts.length;
        displayPage(0);

    } catch (e) {
        Notiflix.Notify.failure("Error: " + e.message);
    } finally {
        Notiflix.Loading.remove();
    }
});

async function displayPage(page) {
    currentPage = page;

    const productContainer = document.getElementById("st-product-container");
    productContainer.innerHTML = "";

    const start = page * 6;
    const end = start + 6;
    const pageProducts = allProducts.slice(start, end);

    pageProducts.forEach((product) => {
        productContainer.innerHTML += `<div class="col-xl-4 col-lg-6 col-md-6">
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

    //Rendering Pagination Button
    const paginationContainer = document.getElementById("st-pagination-container");
    paginationContainer.innerHTML = "";

    let totalPages = Math.ceil(allProducts.length / 6);

    if (totalPages > 1) {
        let buttonsHtml = "";

        // Prev Button
        if (currentPage > 0) {
            buttonsHtml += `<button onclick="displayPage(${currentPage - 1})" class="btn btn-outline-secondary me-1">Prev</button>`;
        }

        // Page Numbers
        for (let i = 0; i < totalPages; i++) {
            if (i === currentPage) {
                buttonsHtml += `<button onclick="displayPage(${i})" class="btn btn-primary fw-bold ms-1 me-1">${i + 1}</button>`;
            } else {
                buttonsHtml += `<button onclick="displayPage(${i})" class="btn btn-outline-secondary ms-1 me-1">${i + 1}</button>`;
            }
        }

        // Next Button
        if (currentPage < totalPages - 1) {
            buttonsHtml += `<button onclick="displayPage(${currentPage + 1})" class="btn btn-outline-secondary ms-1">Next</button>`;
        }

        paginationContainer.innerHTML = buttonsHtml;
    }
}