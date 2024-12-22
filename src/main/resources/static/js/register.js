// Select the role dropdown and store name field
const roleSelect = document.getElementById('role');
const storeNameField = document.getElementById('storeNameField');

// Show or hide the store name field based on role selection
roleSelect.addEventListener('change', function () {
    if (roleSelect.value === 'store_owner') {
        storeNameField.style.display = 'block'; // Show the field
        document.getElementById('storeName').setAttribute('required', 'true'); // Make it required
    } else {
        storeNameField.style.display = 'none'; // Hide the field
        document.getElementById('storeName').removeAttribute('required'); // Remove required attribute
    }
});

// Select the form
const form = document.getElementById('registerForm');

// Attach a submit event listener
form.addEventListener('submit', async function (event) {
    event.preventDefault(); // Prevent the default form submission

    // Collect form data
    const formData = {
        username: document.getElementById('username').value,
        email: document.getElementById('email').value,
        password: document.getElementById('password').value,
        confirmPassword: document.getElementById('confirmPassword').value,
        role: document.getElementById('role').value,
        storeName: document.getElementById('storeName').value || null // Include storeName only if it's filled
    };

    try {
        // Send the JSON data using fetch
        const response = await fetch('/register', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(formData)
        });

        if (response.ok) {
            // Handle success (e.g., redirect or show a message)
            alert('Registration successful!');
        } else {
            // Handle errors
            const error = await response.json();
            alert('Error: ' + (error.message || 'Failed to register.'));
        }
    } catch (error) {
        alert('Error: ' + error.message);
    }
});