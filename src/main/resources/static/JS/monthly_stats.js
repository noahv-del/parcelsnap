const monthlyChartCtx = document.getElementById('monthlyChart').getContext('2d');
const monthlyChart = new Chart(monthlyChartCtx, {
    type: 'bar',
    data: {
        labels: [
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        ],
        datasets: [
            {
                label: 'Parcels Received',
                data: [], // Fetched data will go here
                backgroundColor: 'rgba(54, 162, 235, 0.6)',
                borderColor: 'rgba(54, 162, 235, 1)',
                borderWidth: 1,
            },
            {
                label: 'Parcels Picked Up',
                data: [], // Fetched data will go here
                backgroundColor: 'rgba(255, 99, 132, 0.6)',
                borderColor: 'rgba(255, 99, 132, 1)',
                borderWidth: 1,
            }
        ]
    },
    options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: {
            x: {
                title: { display: true, text: 'Month' },
            },
            y: {
                beginAtZero: true,
                title: { display: true, text: 'Number of Parcels' },
            }
        }
    }
});

const fetchMonthlyStats = (year) => {
    Promise.all([
        fetch(`/api/stats/monthly-received?year=${year}`).then(res => res.json()),
        fetch(`/api/stats/monthly-picked-up?year=${year}`).then(res => res.json())
    ]).then(([receivedData, pickedUpData]) => {
        const receivedCounts = Array(12).fill(0);
        const pickedUpCounts = Array(12).fill(0);

        Object.keys(receivedData).forEach(month => {
            receivedCounts[month - 1] = receivedData[month];
        });
        Object.keys(pickedUpData).forEach(month => {
            pickedUpCounts[month - 1] = pickedUpData[month];
        });

        monthlyChart.data.datasets[0].data = receivedCounts;
        monthlyChart.data.datasets[1].data = pickedUpCounts;
        monthlyChart.update();
    }).catch(err => console.error('Error fetching monthly stats:', err));
};

// Initialize with current year
const currentYear = new Date().getFullYear();
fetchMonthlyStats(currentYear);

// Handle Year Selector
const yearSelector = document.getElementById('yearSelector');
yearSelector.addEventListener('change', (event) => {
    fetchMonthlyStats(event.target.value);
});
