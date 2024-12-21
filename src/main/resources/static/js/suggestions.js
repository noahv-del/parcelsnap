function getSuggestions() {
    let query = document.getElementById('customer-search').value.trim();
    query = query.toString();

    if (query.length >= 1) { // Start searching after 1 character
        fetch('/data/search-suggestions?query=' + encodeURIComponent(query))
            .then(response => response.json())
            .then(data => {
                const suggestionsList = document.getElementById('suggestions');
                suggestionsList.innerHTML = ''; // Clear previous suggestions
                if (data.length > 0) {
                    suggestionsList.style.display = 'block';
                    data.forEach(user => {
                        const li = document.createElement('li');
                        li.classList.add('list-group-item', 'list-group-item-action');
                        li.textContent = user.username;
                        li.onclick = function() {
                            document.getElementById('customer-search').value = user.username; // Fill the input
                            suggestionsList.style.display = 'none'; // Hide suggestions
                        };
                        suggestionsList.appendChild(li);
                    });
                } else {
                    suggestionsList.style.display = 'none';
                }
            })
            .catch(error => console.error('Error fetching suggestions:', error));
    } else {
        document.getElementById('suggestions').style.display = 'none';
    }
}
