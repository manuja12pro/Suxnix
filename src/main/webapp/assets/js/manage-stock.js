window.addEventListener("load", async () => {
    Notiflix.Loading.dots("Please Wait loading", {
        clickToClose: false,
        svgColor: '#118B50'
    });
    try {
        await loadProductName();
        await loadStockData();
    } finally {
        Notiflix.Loading.remove(1000);
    }
});

async function loadProductName() {
    try {
        const response = await fetch("api/data/product_name");
        if (response.ok) {
            const data = await response.json();
            const productNameSelect = document.getElementById("productSelect");
            data.productNames.forEach((names) => {
                const option = document.createElement("option");
                option.value = names;
                option.innerHTML = names;
                productNameSelect.appendChild(option);
            });
        } else {
            Notiflix.Notify.failure("Product Name loading failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}

async function updateStock() {
    Notiflix.Loading.dots("Wait...", {
        clickToClose: false,
        svgColor: '#118B50'
    });

    let productName = document.getElementById("productSelect");
    let productPrice = document.getElementById("productPrice");
    let productQuantity = document.getElementById("productQuantity");

    const updateStockObj = {
        productTitle: productName.value,
        price: productPrice.value,
        qty: productQuantity.value
    }

    try {
        const response = await fetch("api/admin/update_stock", {
            method: "POST",
            headers: {
                "Content-Type": 'application/json'
            },
            body: JSON.stringify(updateStockObj)
        });

        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                Notiflix.Report.success(
                    'Suxnix',
                    data.message
                );
                loadStockData();
            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure("Update Stock Process failed! Please try again", {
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

async function loadStockData() {
    try {
        const tbody = document.getElementById("stock-listing-tbody");
        tbody.innerHTML = "";
        const response = await fetch("api/data/stocks");
        if (response.ok) {
            const data = await response.json();
            data.stocks.forEach((stock) => {
                tbody.innerHTML += ` <tr>
                        <td>#ST${stock.id}</td>
                        <td>${stock.product}</td>
                         <td>Rs.${
                    new Intl.NumberFormat("en-US", {
                        minimumFractionDigits: 2,
                    }).format(stock.price)
                }</td>
                        <td>${stock.qty}</td>
                        <td>${stock.create}</td>
                        <td>${stock.update}</td>                   
                        <td><span class="badge ${stock.status === 'APPROVED' ? 'bg-info' : stock.status === 'PENDING' ? 'bg-danger' : 'bg-secondary'}">${stock.status}</span></td>  
                        <td><button onclick="deleteStock(${stock.id})" class="btn btn-sm btn-outline-danger"><i class="bi bi-trash"></i></button></td>                    
                    </tr>`;
            });
        } else {
            Notiflix.Notify.failure("Stock data loading failed", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}

async function deleteStock(stockId){
    Notiflix.Confirm.show(
        'Delete Stock',
        'Are you sure you want to delete this stock?',
        'Yes',
        'No',
        async function () {

            Notiflix.Loading.dots("Deleting...", {
                clickToClose: false,
                svgColor: '#118B50'
            });

            const stock={
                stockId: stockId
            }

            try {
                const response = await fetch(`api/data/deleteStock`,{
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(stock)
                });
                if (response.ok) {
                    const data = await response.json();
                    if (data.status) {
                        Notiflix.Report.success('Success', data.message);
                        loadStockData();
                    } else {
                        Notiflix.Notify.failure(data.message, {
                            position: 'center-top'
                        });
                    }
                } else {
                    Notiflix.Notify.failure("Stock deletion failed!", {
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
        },
        function () {
        }
    );
}