// =====================================================
// SECTION NAVIGATION
// =====================================================

function showSection(sectionId, button = null) {

    // Hide all sections
    const sections = document.querySelectorAll(".section");

    sections.forEach(function(section) {
        section.classList.add("hidden");
    });


    // Show selected section
    const selectedSection = document.getElementById(sectionId);

    if (selectedSection) {
        selectedSection.classList.remove("hidden");
    }


    // Remove active class from all navigation buttons
    const navButtons = document.querySelectorAll(".nav-btn");

    navButtons.forEach(function(btn) {
        btn.classList.remove("active");
    });


    // Add active class to clicked button
    if (button) {
        button.classList.add("active");
    }


    // Load dashboard statistics when dashboard is opened
    if (sectionId === "home") {
        loadDashboardStats();
    }


    // Load donors when donor section is opened
    if (sectionId === "donors") {
        loadDonors();
    }
}


// =====================================================
// DONOR REGISTRATION FORM
// =====================================================

function showDonorForm() {

    const formCard = document.getElementById("donorFormCard");

    if (formCard) {
        formCard.classList.remove("hidden");
    }


    // Scroll to form
    if (formCard) {
        formCard.scrollIntoView({
            behavior: "smooth"
        });
    }
}


// =====================================================
// HIDE DONOR FORM
// =====================================================

function hideDonorForm() {

    const formCard = document.getElementById("donorFormCard");

    const form = document.getElementById("donorForm");

    const message = document.getElementById("donorFormMessage");


    if (formCard) {
        formCard.classList.add("hidden");
    }


    if (form) {
        form.reset();
    }


    if (message) {
        message.innerHTML = "";
    }
}


// =====================================================
// DONOR FORM SUBMISSION
// =====================================================

document.addEventListener("DOMContentLoaded", function() {

    const donorForm = document.getElementById("donorForm");


    if (donorForm) {

        donorForm.addEventListener("submit", function(event) {

            event.preventDefault();


            // Get form values
            const name =
                document.getElementById("donorName").value.trim();

            const bloodGroup =
                document.getElementById("donorBloodGroup").value;

            const age =
                document.getElementById("donorAge").value;

            const gender =
                document.getElementById("donorGender").value;

            const phone =
                document.getElementById("donorPhone").value.trim();

            const city =
                document.getElementById("city").value.trim();

            const availability =
                document.getElementById("donorAvailability").value;

            const lastDonationDate =
                document.getElementById("lastDonationDate").value;


            const message =
                document.getElementById("donorFormMessage");


            // =================================================
            // VALIDATION
            // =================================================

            if (name === "") {

                message.innerHTML =
                    "Please enter donor name.";

                return;
            }


            // Name should contain only letters and spaces
            const namePattern = /^[A-Za-z ]+$/;

            if (!namePattern.test(name)) {

                message.innerHTML =
                    "Donor name should contain only letters.";

                return;
            }


            // Blood group validation
            if (bloodGroup === "") {

                message.innerHTML =
                    "Please select a blood group.";

                return;
            }


            // Age validation
            if (age === "") {

                message.innerHTML =
                    "Please enter donor age.";

                return;
            }


            const ageNumber = Number(age);

            if (ageNumber < 18 || ageNumber > 65) {

                message.innerHTML =
                    "Donor age must be between 18 and 65.";

                return;
            }


            // Gender validation
            if (gender === "") {

                message.innerHTML =
                    "Please select gender.";

                return;
            }


            // Phone validation
            const phonePattern = /^[0-9]{10,15}$/;

            if (!phonePattern.test(phone)) {

                message.innerHTML =
                    "Phone number must contain 10 to 15 digits.";

                return;
            }


            // City validation
            if (city === "") {

                message.innerHTML =
                    "Please enter city.";

                return;
            }


            const cityPattern = /^[A-Za-z ]+$/;

            if (!cityPattern.test(city)) {

                message.innerHTML =
                    "City should contain only letters.";

                return;
            }


            // =================================================
            // SEND DATA TO JAVA SERVER
            // =================================================

            message.innerHTML =
                "Registering donor...";


            const donorData =
    "name=" + encodeURIComponent(name) +
    "&bloodGroup=" + encodeURIComponent(bloodGroup) +
    "&age=" + encodeURIComponent(age) +
    "&gender=" + encodeURIComponent(gender) +
    "&phone=" + encodeURIComponent(phone) +
    "&city=" + encodeURIComponent(city) +
    "&availability=" + encodeURIComponent(availability) +
    "&lastDonationDate=" + encodeURIComponent(lastDonationDate);


            fetch("api/donors", {

                method: "POST",

                headers: {
                    "Content-Type":
                        "application/x-www-form-urlencoded"
                },

                body: donorData

            })

            .then(function(response) {

                return response.text()
                    .then(function(text) {

                        return {
                            status: response.status,
                            text: text
                        };

                    });

            })

            .then(function(result) {

                console.log(
                    "Java server response:",
                    result.text
                );


                // Successful registration
                if (result.status === 200) {

                    message.innerHTML =
                        "Donor registered successfully!";


                    // Clear form
                    donorForm.reset();


                    // Reload donor records
                    loadDonors();


                    // Reload dashboard statistics
                    loadDashboardStats();


                    // Hide form after successful registration
                    setTimeout(function() {

                        hideDonorForm();

                    }, 1500);

                }

                else {

                    message.innerHTML =
                        result.text ||
                        "Unable to register donor.";

                }

            })

            .catch(function(error) {

                console.error(
                    "Registration error:",
                    error
                );


                message.innerHTML =
                    "Unable to connect to Java server.";

            });

        });

    }

});


// =====================================================
// LOAD DASHBOARD STATISTICS
// =====================================================

function loadDashboardStats() {

    const totalDonors =
        document.getElementById("totalDonors");

    const availableDonors =
        document.getElementById("availableDonors");

    const totalRequests =
        document.getElementById("totalRequests");

    const pendingRequests =
        document.getElementById("pendingRequests");


    // If dashboard elements do not exist,
    // do not make the request
    if (!totalDonors ||
        !availableDonors ||
        !totalRequests ||
        !pendingRequests) {

        return;
    }


    fetch("api/stats")

        .then(function(response) {

            return response.json();

        })

        .then(function(data) {

            totalDonors.textContent =
                data.totalDonors;

            availableDonors.textContent =
                data.availableDonors;

            totalRequests.textContent =
                data.totalRequests;

            pendingRequests.textContent =
                data.pendingRequests;

        })

        .catch(function(error) {

            console.error(
                "Error loading dashboard statistics:",
                error
            );

        });
}


// =====================================================
// LOAD DONORS
// =====================================================

function loadDonors() {
    fetch("api/donors")
        .then(function(response) {
            if (!response.ok) {
                throw new Error("Failed to load donors");
            }

            return response.json();
        })
        .then(function(donors) {
            const tableBody = document.getElementById("donorTableBody");

            if (!tableBody) {
                return;
            }

            if (donors.length === 0) {
                tableBody.innerHTML = `
                    <tr>
                        <td colspan="6">No donor records available.</td>
                    </tr>
                `;
                return;
            }

            tableBody.innerHTML = "";

            donors.forEach(function(donor) {
                const row = document.createElement("tr");

                row.innerHTML = `
                    <td>${donor.donorId}</td>
                    <td>${donor.name}</td>
                    <td>${donor.bloodGroup}</td>
                    <td>${donor.city}</td>
                    <td>${donor.availability}</td>
                    <td>
                        <button
                            class="outline-btn"
                            onclick="deleteDonor(${donor.donorId})">
                            Delete
                        </button>
                    </td>
                `;

                tableBody.appendChild(row);
            });
        })
        .catch(function(error) {
            console.error("Error loading donors:", error);
        });
}


// =====================================================
// DELETE DONOR
// =====================================================

function deleteDonor(donorId) {

    const confirmation =
        confirm(
            "Are you sure you want to delete this donor?"
        );


    if (!confirmation) {
        return;
    }


    fetch(
        "api/donors?id="
        + encodeURIComponent(donorId),
        {
            method: "DELETE"
        }
    )

    .then(function(response) {

        return response.text();

    })

    .then(function(result) {

        alert(result);

        loadDonors();

        loadDashboardStats();

    })

    .catch(function(error) {

        console.error(
            "Delete error:",
            error
        );

        alert(
            "Unable to delete donor."
        );

    });
}


// =====================================================
// FIND DONOR
// =====================================================

function findDonors() {

    const bloodGroup =
        document.getElementById("bloodGroup").value;

    const city =
        document.getElementById("city").value.trim();

    const results =
        document.getElementById("matchingResults");


    if (bloodGroup === "") {

        results.innerHTML =
            "Please select a blood group.";

        return;
    }


    fetch(
        "api/match" +
        "?blood_group=" +
        encodeURIComponent(bloodGroup) +
        "&city=" +
        encodeURIComponent(city)
    )

    .then(function(response) {

        return response.json();

    })

    .then(function(donors) {

        if (donors.length === 0) {

            results.innerHTML =
                "<p>No compatible donors found.</p>";

            return;
        }


        let html = "<h3>Compatible Donors</h3>";


        donors.forEach(function(donor) {

            html += `
                <div class="content-card">
                    <strong>${donor.name}</strong>
                    <p>
                        Blood Group: ${donor.blood_group}
                    </p>
                    <p>
                        City: ${donor.city}
                    </p>
                    <p>
                        Phone: ${donor.phone}
                    </p>
                </div>
            `;

        });


        results.innerHTML = html;

    })

    .catch(function(error) {

        console.error(
            "Matching error:",
            error
        );

        results.innerHTML =
            "Unable to find donors.";

    });
}


// =====================================================
// LOGOUT
// =====================================================

async function logout() {
    try {
        const response = await fetch("logout", {
            method: "GET",
            credentials: "same-origin"
        });

        if (!response.ok) {
            throw new Error("Logout failed");
        }

        sessionStorage.clear();
        window.location.href = "login";

    } catch (error) {
        console.error("Logout error:", error);
        alert("Unable to log out. Please check the server.");
    }
}


// =====================================================
// PAGE LOAD
// =====================================================

document.addEventListener(
    "DOMContentLoaded",
    function() {

        loadDashboardStats();

    }
);// =====================================================
// LOGIN
// =====================================================

document.addEventListener("DOMContentLoaded", function () {

    const loginForm = document.getElementById("loginForm");

    // If this is the dashboard page, there is no login form.
    if (!loginForm) {
        return;
    }

    loginForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const email =
            document.getElementById("email").value.trim();

        const password =
            document.getElementById("password").value;

        const message =
            document.getElementById("loginMessage");


        // =================================================
        // EMAIL VALIDATION
        // =================================================

        if (email === "") {

            if (message) {
                message.innerText =
                    "Please enter your email.";
            } else {
                alert("Please enter your email.");
            }

            return;
        }


        const emailPattern =
            /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

        if (!emailPattern.test(email)) {

            if (message) {
                message.innerText =
                    "Please enter a valid email address.";
            } else {
                alert("Please enter a valid email address.");
            }

            return;
        }


        // =================================================
        // PASSWORD VALIDATION
        // =================================================

        if (password === "") {

            if (message) {
                message.innerText =
                    "Please enter your password.";
            } else {
                alert("Please enter your password.");
            }

            return;
        }


        if (password.length < 8) {

            if (message) {
                message.innerText =
                    "Password must contain at least 8 characters.";
            } else {
                alert(
                    "Password must contain at least 8 characters."
                );
            }

            return;
        }


        if (!/[A-Z]/.test(password)) {

            if (message) {
                message.innerText =
                    "Password must contain at least one uppercase letter.";
            } else {
                alert(
                    "Password must contain at least one uppercase letter."
                );
            }

            return;
        }


        if (!/[a-z]/.test(password)) {

            if (message) {
                message.innerText =
                    "Password must contain at least one lowercase letter.";
            } else {
                alert(
                    "Password must contain at least one lowercase letter."
                );
            }

            return;
        }


        if (!/[0-9]/.test(password)) {

            if (message) {
                message.innerText =
                    "Password must contain at least one number.";
            } else {
                alert(
                    "Password must contain at least one number."
                );
            }

            return;
        }


        if (!/[^A-Za-z0-9]/.test(password)) {

            if (message) {
                message.innerText =
                    "Password must contain at least one special symbol.";
            } else {
                alert(
                    "Password must contain at least one special symbol."
                );
            }

            return;
        }


        // =================================================
        // SHOW LOGIN MESSAGE
        // =================================================

        if (message) {
            message.innerText = "Logging in...";
        }


        // =================================================
        // SEND LOGIN REQUEST TO JAVA SERVER
        // =================================================

        try {

            const response = await fetch(
                "login",
                {
                    method: "POST",

                    headers: {
                        "Content-Type":
                            "application/x-www-form-urlencoded"
                    },

                    body:
                        "email=" +
                        encodeURIComponent(email) +
                        "&password=" +
                        encodeURIComponent(password)
                }
            );


            const result =
                await response.text();


            console.log(
                "Login Server Response:",
                result
            );


            // =================================================
            // SUCCESSFUL LOGIN
            // =================================================

            if (
                response.ok &&
                result.startsWith("LOGIN_SUCCESS")
            ) {

                const parts =
                    result.split("|");


                // LoginServer returns:
                // LOGIN_SUCCESS | userId | name | role

                const userId =
                    parts.length > 1
                        ? parts[1]
                        : "";

                const userName =
                    parts.length > 2
                        ? parts[2]
                        : "";

                const userRole =
                    parts.length > 3
                        ? parts[3]
                        : "DONOR";


                // =================================================
                // SAVE LOGIN INFORMATION
                // =================================================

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

                sessionStorage.setItem(
                    "loggedIn",
                    "true"
                );


                if (message) {
                    message.innerText =
                        "Login successful!";
                }


                // =================================================
                // GO TO DASHBOARD
                // =================================================

                setTimeout(function () {

                    window.location.href =
                        "dashboard";

                }, 500);


            } else {

                // =================================================
                // LOGIN FAILED
                // =================================================

                if (message) {

                    message.innerText =
                        result ||
                        "Invalid email or password.";

                } else {

                    alert(
                        result ||
                        "Invalid email or password."
                    );
                }
            }


        } catch (error) {

            console.error(
                "Login error:",
                error
            );


            if (message) {

                message.innerText =
                    "Unable to connect to login server.";

            } else {

                alert(
                    "Unable to connect to login server."
                );
            }
        }

    });

});


function showRequestForm() {
    document.getElementById("requestFormCard")
        .classList.remove("hidden");

    document.getElementById("requestFormCard")
        .scrollIntoView({ behavior: "smooth" });
}

function hideRequestForm() {
    document.getElementById("requestFormCard")
        .classList.add("hidden");
}


// =====================================================
// BLOOD REQUEST FORM SUBMISSION
// =====================================================

document.addEventListener("DOMContentLoaded", function () {

    const requestForm = document.getElementById("bloodRequestForm");
    const message = document.getElementById("requestFormMessage");

    if (!requestForm) {
        return;
    }

    requestForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        message.textContent = "Submitting blood request...";

        const requestData = new URLSearchParams(
            new FormData(requestForm)
        );

        try {
            const response = await fetch("/BloodDonorManagement/api/blood-requests", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded"
                },
                body: requestData
            });

            const result = await response.json();

            if (!response.ok || !result.success) {
                throw new Error(result.message || "Unable to submit request.");
            }

            message.textContent = "Blood request submitted successfully!";

            requestForm.reset();

            // Refresh dashboard statistics
            loadDashboardStats();

        } catch (error) {

            console.error("Blood request error:", error);

            message.textContent = error.message ||
                "Unable to connect to the server.";
        }
    });

});

async function submitBloodRequest(event) {
    event.preventDefault();

    const form = document.getElementById("bloodRequestForm");
    const message = document.getElementById("requestFormMessage");

    message.textContent = "Submitting request...";

    const formData = new URLSearchParams(new FormData(form));

    try {
        const response = await fetch("api/blood-requests", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData
        });

        const result = await response.json();

        if (!response.ok || !result.success) {
            throw new Error(result.message || "Request submission failed.");
        }

        message.textContent = "Blood request submitted successfully!";
        form.reset();

        loadBloodRequests();
        if (typeof loadDashboardStats === "function") {
            loadDashboardStats();
        }

    } catch (error) {
        console.error("Blood request submission error:", error);
        message.textContent = error.message;
    }
}
async function findCompatibleDonors() {
    const bloodGroup = document.getElementById("bloodGroup").value;
    const city = document.getElementById("donorCity").value.trim();
    const results = document.getElementById("donorResults");

    if (!city) {
        results.textContent = "Please enter a city.";
        return;
    }

    results.textContent = "Searching for compatible donors...";

    try {
        const response = await fetch(
            `api/match?bloodGroup=${encodeURIComponent(bloodGroup)}&city=${encodeURIComponent(city)}`
        );

        if (!response.ok) {
            throw new Error("Donor search failed. Please try again.");
        }

        const donors = await response.json();

        if (!Array.isArray(donors) || donors.length === 0) {
            results.textContent = "No compatible donors found.";
            return;
        }

        results.innerHTML = donors.map(donor => `
            <div class="donor-result">
                <h3>${donor.name}</h3>
                <p>Blood Group: ${donor.bloodGroup}</p>
                <p>City: ${donor.city}</p>
                <p>Phone: ${donor.phone}</p>
            </div>
        `).join("");

    } catch (error) {
        console.error(error);
        results.textContent = error.message;
    }
}

async function loadBloodRequests() {
    const tableBody = document.getElementById("requestTableBody");

    if (!tableBody) return;

    tableBody.innerHTML =
        '<tr><td colspan="7">Loading requests...</td></tr>';

    try {
        const response = await fetch(
            "/BloodDonorManagement/api/blood-requests"
        );

        if (!response.ok) {
            throw new Error(
                response.status === 401
                    ? "Please log in again."
                    : "Unable to load blood requests."
            );
        }

        const requests = await response.json();

        if (requests.length === 0) {
            tableBody.innerHTML =
                '<tr><td colspan="7">No blood requests available.</td></tr>';
            return;
        }

        tableBody.innerHTML = "";

        requests.forEach(request => {
            const row = document.createElement("tr");

            [
                request.request_id,
                request.patient_name,
                request.blood_group,
                request.units_required,
                request.hospital_name,
                request.hospital_city,
                request.request_status
            ].forEach(value => {
                const cell = document.createElement("td");
                cell.textContent = value ?? "";
                row.appendChild(cell);
            });

            tableBody.appendChild(row);
        });

    } catch (error) {
        console.error("Blood request loading error:", error);

        tableBody.innerHTML =
            `<tr><td colspan="7">${error.message}</td></tr>`;
    }
}
document.addEventListener("DOMContentLoaded", () => {
    loadBloodRequests();
});