let params = new URLSearchParams(window.location.search);
const userEmail = params.get("email");

async function updateNewPassword() {
    Notiflix.Loading.dots("Wait...", {
        clickToClose: false,
        svgColor: '#118B50'
    });

    let password = document.getElementById("password");
    let confirmPassword = document.getElementById("confirm_password");

    const updatePasswordObj = {
        email: userEmail,
        password: password.value,
        confirmPassword: confirmPassword.value
    }

    try {
        const response = await fetch("api/users/update-password", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(updatePasswordObj)
        });

        if (response.ok) {
            const data = await response.json();
            console.log(data);
            if (data.status) {
                Notiflix.Report.success(
                    'Suxnix',
                    data.message,
                    'Okay',
                    () => {
                        window.location = "login.html"
                    },
                );
            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure("reset password process failed!", {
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