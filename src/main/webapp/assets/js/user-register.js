async function userRegister() {
    Notiflix.Loading.dots("Wait...",{
        clickToClose: false,
        svgColor: '#118B50'
    });

    let firstName = document.getElementById("fast-name");
    let lastName = document.getElementById("last-name");
    let email = document.getElementById("email");
    let password = document.getElementById("password");
    let confirmPassword = document.getElementById("confirm-password");

    const user = {
        firstName: firstName.value,
        lastName: lastName.value,
        email: email.value,
        password: password.value,
        confirmPassword: confirmPassword.value
    }

    try {
        const response = await fetch("api/users/register", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(user)
        });

        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                Notiflix.Report.success(
                    'Suxnix',
                    data.message,
                    'Okay',
                );
            } else {
                Notiflix.Notify.failure(data.message,{
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure('Something went wrong. Please check your credentials',{
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message,{
            position: 'center-top'
        });
    } finally {
        Notiflix.Loading.remove(1000);
    }
}