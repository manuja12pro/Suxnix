window.addEventListener("load", async () => {
    Notiflix.Loading.dots("Profile Data is loading", {
        clickToClose: false,
        svgColor: '#118B50'
    });
    try {
        await getCities();
        await loadUserData();
    } finally {
        Notiflix.Loading.remove(1000);
    }
});

async function loadUserData() {
    try {
        const response = await fetch("api/profiles/user_profile");
        if (response.ok) {
            if (response.redirected) {
                window.location.href = response.url;
                return;
            }
            const data = await response.json();
            document.getElementById("userName").innerHTML = data.user.firstName + " " + data.user.lastName;
            document.getElementById("userEmail").innerHTML = data.user.email;
            document.getElementById("firstName").value = data.user.firstName;
            document.getElementById("lastName").value = data.user.lastName;
            document.getElementById("emailInput").value = data.user.email;
            document.getElementById("phoneInput").value = data.user.mobile ? data.user.mobile : " ";
            document.getElementById("lineOne").value = data.user.lineOne ? data.user.lineOne : " ";
            document.getElementById("lineTwo").value = data.user.lineTwo ? data.user.lineTwo : " ";
            document.getElementById("postalCode").value = data.user.postalCode ? data.user.postalCode : " ";
            document.getElementById("citySelect").value = data.user.cityId ? data.user.cityId : 0;

        } else {
            Notiflix.Report.failure(
                'Suxnix',
                data.message,
                'Okay',
                () => {
                    window.location = "login.html"
                },
            );
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}

async function getCities() {
    try {
        const response = await fetch("api/data/cities");
        if (response.ok) {
            const data = await response.json();
            const citySelect = document.getElementById("citySelect");
            data.cities.forEach((city) => {
                const option = document.createElement("option");
                option.value = city.id;
                option.innerHTML = city.name;
                citySelect.appendChild(option);
            });
        } else {
            Notiflix.Notify.failure("Cities loading failed!")
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}

async function saveChanges() {
    let email = document.getElementById("emailInput");
    let phone = document.getElementById("phoneInput");
    let lineOne = document.getElementById("lineOne");
    let lineTwo = document.getElementById("lineTwo");
    let postalCode = document.getElementById("postalCode");
    let citySelect = document.getElementById("citySelect");

    const changes = {
        email: email.value,
        mobile: phone.value,
        lineOne: lineOne.value,
        lineTwo: lineTwo.value,
        postalCode: postalCode.value,
        cityId: citySelect.value
    }

    try {
        const response = await fetch("api/profiles/update-profile", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(changes)
        });

        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                Notiflix.Report.success(
                    'Suxnix',
                    data.message,
                    'Okay',
                );
                document.querySelectorAll('#profileForm input, #profileForm select')
                    .forEach(el => el.disabled = true);
                document.getElementById('saveBtn').style.display = 'none';
            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure('Server error! Please try again later', {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}

async function logOut() {
    Notiflix.Loading.pulse("Wait...", {
        clickToClose: false,
        svgColor: '#118B50'
    });

    try {
        const response = await fetch("api/users/logout", {
            method: "GET",
            credentials: "include"
        });
        if (response.ok) {
            Notiflix.Report.success(
                'Suxnix',
                "Logout successful",
                'Okay',
                () => {
                    window.location = "login.html"
                },
            );
        } else {
            Notiflix.Notify.failure("Something went wrong. Log Out process failed!", {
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
