document.addEventListener("DOMContentLoaded", function () {
    const form = document.getElementById("registerForm");

    if (!form) {
        console.error("Registration form not found.");
        return;
    }

    // Registration submission is handled in register.html.
    // This file validates the fields without adding another submit handler.
    form.addEventListener("submit", function (event) {
        const name = form.querySelector('[name="name"]');
        const email = form.querySelector('[name="email"]');
        const password = form.querySelector('[name="password"]');
        const confirmPassword = form.querySelector('[name="confirmPassword"]');

        if (!name || !email || !password || !confirmPassword) {
            event.preventDefault();
            alert("Please check the registration form fields.");
            return;
        }

        if (!/^[A-Za-z ]+$/.test(name.value.trim())) {
            event.preventDefault();
            alert("Name should contain only letters and spaces.");
            return;
        }

        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value.trim())) {
            event.preventDefault();
            alert("Please enter a valid email address.");
            return;
        }

        const strongPassword =
            /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z\d]).{8,}$/;

        if (!strongPassword.test(password.value)) {
            event.preventDefault();
            alert("Password must contain uppercase, lowercase, number, special character, and at least 8 characters.");
            return;
        }

        if (password.value !== confirmPassword.value) {
            event.preventDefault();
            alert("Passwords do not match.");
        }
    });
});