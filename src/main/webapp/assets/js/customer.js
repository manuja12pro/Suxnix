window.addEventListener("load", async ()=>{
    Notiflix.Loading.dots("Customers are loading", {
        clickToClose: false,
        svgColor: '#118B50'
    });
    try {
        await  loadCustomerData();
    } finally {
        Notiflix.Loading.remove(1000);
    }
});

async function loadCustomerData(){
    try {
        const tbody = document.getElementById("customer-listing-tbody");
        tbody.innerHTML = "";
        const response = await fetch("api/data/customers");
        if (response.ok) {
            const data = await response.json();
            data.customers.forEach((customer) => {
                tbody.innerHTML += ` <tr>
                        <td>#CU${customer.id}</td>
                        <td>${customer.fullName}</td>
                        <td>${customer.email}</td>
                        <td>${customer.create}</td>
                        <td>${customer.update}</td>                    
                        <td><span class="badge bg-info">${customer.status}</span></td>
                    </tr>`;
            });
        } else {
            Notiflix.Notify.failure("Customer data loading failed", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}