async function adminLogin() {
    Notiflix.Loading.dots("Wait...", {
        clickToClose: false,
        svgColor: '#118B50'
    });

    let username = document.getElementById("username");
    let password = document.getElementById("password");

    const adminLoginObj = {
        username: username.value,
        password: password.value
    }

    try {
        const response = await fetch("api/admin/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(adminLoginObj)
        });

        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                Notiflix.Report.success(
                    'Suxnix',
                    data.message,
                    'Okay',
                    () => {
                        window.location = "admin-dashboard.html"
                    },
                );
            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure("Login failed! Please try again", {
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