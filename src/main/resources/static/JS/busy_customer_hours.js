// Initialize empty data
let pickedUpData = Array(24).fill(0); // 24 hours
const currentHour = new Date().getHours(); // Current hour

// Chart.js Configuration
const ctx = document.getElementById('popularTimesChart').getContext('2d');
const pickedUpChart = new Chart(ctx, {
    type: 'bar',
    data: {
        labels: Array.from({length: 24}, (_, i) => `${i}:00`),
        datasets: [{
            label: 'Parcels Picked Up',
            data: pickedUpData,
            backgroundColor: pickedUpData.map((_, i) =>
                i === currentHour ? 'rgba(255, 99, 132, 0.8)' : 'rgba(54, 162, 235, 0.6)'
            ),
            borderColor: 'rgba(54, 162, 235, 1)',
            borderWidth: 1,
        }]
    },
    options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: {
            x: {
                title: { display: true, text: 'Hour of the Day' },
            },
            y: {
                beginAtZero: true,
                title: { display: true, text: 'Number of Parcels Picked Up' },
            }
        }
    }
});

// Fetch Data for the Selected Day
const fetchPickedUpData = (date) => {
    fetch(`/api/stats/picked-up?date=${date}`)
        .then(response => response.json())
        .then(data => {
            updateChart(data);
        })
        .catch(error => console.error('Error fetching data:', error));
};

// Update Chart with New Data
const updateChart = (data) => {
    const labels = Array.from({length: 24}, (_, i) => `${i}:00`);
    const values = Array(24).fill(0);

    // Map data into values array
    Object.keys(data).forEach(hour => {
        values[hour] = data[hour];
    });

    // Update chart datasets
    pickedUpChart.data.labels = labels;
    pickedUpChart.data.datasets[0].data = values;
    pickedUpChart.data.datasets[0].backgroundColor = values.map((_, i) =>
        i === currentHour ? 'rgba(255, 99, 132, 0.8)' : 'rgba(54, 162, 235, 0.6)'
    );
    pickedUpChart.update();

    // Update Live Label
    const liveLabel = document.getElementById('liveLabel');
    if (values[currentHour] < Math.max(...values)) {
        liveLabel.textContent = 'Live: Less busy than usual';
    } else {
        liveLabel.textContent = 'Live: Busier than usual';
    }
};

// Handle Day Selection
const daySelector = document.getElementById('daySelector');
daySelector.addEventListener('change', (event) => {
    const selectedDate = event.target.value;
    if (selectedDate) {
        fetchPickedUpData(selectedDate);
    }
});

// Initialize with today's data
const today = new Date().toISOString().split('T')[0];
daySelector.value = today;
fetchPickedUpData(today);