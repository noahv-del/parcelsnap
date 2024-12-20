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
        console.log("trying to predict best time for "+selectedDate);
        console.log("calling "+apiUrl)
        try {
            const response = await fetch(apiUrl);
            if (response.ok) {
                const data = await response.json();
                bestTimeContainer.innerHTML = `<p class="text-success"><strong>Best Time to Pick Up:</strong> ${data.bestTime}</p>`;
            } else {
                bestTimeContainer.innerHTML = '<p class="text-danger">Could not fetch the best time. Please try again later.</p>';
            }
        } catch (error) {
            bestTimeContainer.innerHTML = '<p class="text-danger">Error fetching data. Please check your connection.</p>';
        }
    });
});
