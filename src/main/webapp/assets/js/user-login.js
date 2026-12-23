window.onload = function () {
    let email = "";
    let password = "";

    let cookies = document.cookie;

    if (cookies != null) {
        let cookieArray = cookies.split("; ");

        for (let i = 0; i < cookieArray.length; i++) {
            let oneCookie = cookieArray[i];
            if (oneCookie.startsWith("email=")) {
                email = oneCookie.replace("email=", "");
            }
            if (oneCookie.startsWith("password=")) {
                password = oneCookie.replace("password=", "");
            }
        }
    }

    if (email != null && password != null) {
        document.getElementById("email").value = email;
        document.getElementById("password").value = password;
        document.getElementById("terms-check").checked = true;
    }
};

async function logIn() {
    Notiflix.Loading.dots("Wait...", {
        clickToClose: false,
        svgColor: '#118B50'
    });

    let email = document.getElementById("email");
    let password = document.getElementById("password");
    let remember = document.getElementById("terms-check").checked;

    const userLoginObj = {
        email: email.value,
        password: password.value,
        remember: remember
    }

    try {
        const response = await fetch("api/users/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(userLoginObj)
        });

        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                Notiflix.Report.success(
                    'Suxnix',
                    data.message,
                    'Okay',
                    () => {
                        window.location = "index.html"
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