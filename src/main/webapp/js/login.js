document.addEventListener("DOMContentLoaded", function () {

    const loginForm =
        document.getElementById("loginForm");

    if (!loginForm) {
        return;
    }


    loginForm.addEventListener(
        "submit",
        async function (event) {

            event.preventDefault();


            const email =
                document.getElementById("email")
                    .value
                    .trim();


            const password =
                document.getElementById("password")
                    .value;


            const message =
                document.getElementById(
                    "loginMessage"
                );


            if (email === "") {

                message.innerText =
                    "Please enter your email.";

                return;
            }


            if (password === "") {

                message.innerText =
                    "Please enter your password.";

                return;
            }


            message.innerText =
                "Logging in...";


            try {

                const response =
                    await fetch(
                        "login",
                        {
                            method: "POST",

                            headers: {
                                "Content-Type":
                                    "application/x-www-form-urlencoded"
                            },

                            body:
                                "email="
                                + encodeURIComponent(email)
                                + "&password="
                                + encodeURIComponent(password)
                        }
                    );


                const result =
                    await response.text();


                console.log(
                    "Login response:",
                    result
                );


                if (
                    response.ok &&
                    result.startsWith(
                        "LOGIN_SUCCESS"
                    )
                ) {

                    const parts =
                        result.split("|");


                    const userId =
                        parts[1];


                    const userName =
                        parts[2];


                    const userRole =
                        parts[3];


                    // Save login information
                    sessionStorage.setItem(
                        "loggedIn",
                        "true"
                    );


                    sessionStorage.setItem(
                        "userId",
                        userId
                    );


                    sessionStorage.setItem(
                        "userName",
                        userName
                    );


                    sessionStorage.setItem(
                        "userRole",
                        userRole
                    );


                    message.innerText =
                        "Login successful!";


                    // Go to dashboard
                    setTimeout(function () {

                        window.location.href =
                            "dashboard";

                    }, 500);


                } else {

                    message.innerText =
                        result ||
                        "Invalid email or password.";
                }


            } catch (error) {

                console.error(
                    "Login error:",
                    error
                );


                message.innerText =
                    "Unable to connect to login server.";
            }

        }
    );

});