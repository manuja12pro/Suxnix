window.addEventListener("load", async ()=>{
    Notiflix.Loading.dots("Orders are loading", {
        clickToClose: false,
        svgColor: '#118B50'
    });
    try {
        await  loadOrderData();
    } finally {
        Notiflix.Loading.remove(1000);
    }
});

async function loadOrderData(){
    try {
        const tbody = document.getElementById("order-listing-tbody");
        tbody.innerHTML = "";
        const response = await fetch("api/data/orders");
        if (response.ok) {
            const data = await response.json();
            data.orders.forEach((order) => {
                    tbody.innerHTML += ` <tr>
                        <td>#OR${order.id}</td>
                        <td>${order.customer}</td>
                        <td>${order.mobile}</td>
                        <td>${order.lineOne}</td>
                        <td>${order.lineTwo}</td>
                        <td>${order.product}</td>
                        <td>Rs.${
                        new Intl.NumberFormat("en-US", {
                            minimumFractionDigits: 2,
                        }).format(order.total)
                    }</td>
                        <td><span class="badge bg-info">${order.status}</span></td>                      
                    </tr>`;
                });
        } else {
            Notiflix.Notify.failure("Order data loading failed", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}