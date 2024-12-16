import pandas as pd
from sklearn.ensemble import RandomForestRegressor
from sklearn.model_selection import GridSearchCV
import joblib

# Load and preprocess data
file_path = 'combined_data_with_pickup.csv'  # Update the path as needed
data = pd.read_csv(file_path)

data['picked_up_at'] = pd.to_datetime(data['picked_up_at'], format='%d/%m/%Y %H:%M')
data['pickup_date'] = data['picked_up_at'].dt.date
data['pickup_hour'] = data['picked_up_at'].dt.hour
hourly_pickups = data.groupby(['pickup_date', 'pickup_hour']).size().reset_index(name='pickup_count')

X = hourly_pickups[['pickup_date', 'pickup_hour']]
y = hourly_pickups['pickup_count']
X.loc[:, 'pickup_date'] = pd.to_datetime(X['pickup_date']).astype(int) / 10**9

# Train/test split
from sklearn.model_selection import train_test_split
X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)

# Set up the RandomForestRegressor and parameters for GridSearchCV
rf_model = RandomForestRegressor(random_state=42)
param_grid = {
    'n_estimators': [50, 100, 200],
    'max_depth': [None, 10, 20, 30],
    'min_samples_split': [2, 5, 10],
    'min_samples_leaf': [1, 2, 4],
    'bootstrap': [True, False]
}

# Set up GridSearchCV with cross-validation
grid_search = GridSearchCV(estimator=rf_model, param_grid=param_grid, cv=5, n_jobs=-1, verbose=2)
grid_search.fit(X_train, y_train)

# Save the best model
best_model = grid_search.best_estimator_
joblib.dump(best_model, 'best_model.pkl')

print(f"Model trained and saved as 'best_model.pkl'")
