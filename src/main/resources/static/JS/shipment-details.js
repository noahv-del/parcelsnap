document.addEventListener('DOMContentLoaded', () => {
    const checkBestTimeBtn = document.getElementById('checkBestTimeBtn');
    const dateInput = document.getElementById('dateInput');
    const bestTimeContainer = document.getElementById('bestTimeContainer');

    checkBestTimeBtn.addEventListener('click', async () => {
        const selectedDate = dateInput.value;
        if (!selectedDate) {
            bestTimeContainer.innerHTML = '<p class="text-warning">Please select a date.</p>';
            return;
        }

        const apiUrl = `http://10.134.178.170:8000/predict?date=${selectedDate}`;
        console.log("Trying to predict the least busy hour for " + selectedDate);
        console.log("Calling " + apiUrl);
        try {
            const response = await fetch(apiUrl);
            if (response.ok) {
                const data = await response.json();
                bestTimeContainer.innerHTML = `
                    <p class="text-success">
                        <strong>Date:</strong> ${data.date}<br>
                        <strong>Least Busy Hour:</strong> ${data.least_busy_hour}:00<br>
                    </p>`;
            } else {
                bestTimeContainer.innerHTML = '<p class="text-danger">Could not fetch the prediction. Please try again later.</p>';
            }
        } catch (error) {
            bestTimeContainer.innerHTML = '<p class="text-danger">Error fetching data. Please check your connection.</p>';
        }
    });
});
