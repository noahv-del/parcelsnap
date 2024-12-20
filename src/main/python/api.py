from flask import Flask, request, jsonify
from flask_cors import CORS
import pandas as pd
import joblib

# Load the trained model
model_file = 'best_model.pkl'
model = joblib.load(model_file)

app = Flask(__name__)
CORS(app)  # Enable CORS for all routes

@app.route('/predict', methods=['GET'])
def predict_least_busy_hour():
    # Get the date parameter from the request
    date_str = request.args.get('date')
    if not date_str:
        return jsonify({'error': 'Please provide a date in the format YYYY-MM-DD'}), 400

    try:
        # Parse the provided date
        future_date = pd.to_datetime(date_str)
    except ValueError:
        return jsonify({'error': 'Invalid date format. Use YYYY-MM-DD'}), 400

    # Prepare data for prediction
    future_data = pd.DataFrame({
        'pickup_date': [future_date] * 24,
        'pickup_hour': list(range(24))
    })

    # Convert 'pickup_date' to numerical format (seconds since epoch)
    future_data['pickup_date'] = pd.to_datetime(future_data['pickup_date']).view('int64') / 10 ** 9

    # Predict pickup counts for the given date
    predictions = model.predict(future_data)
    future_data['predicted_pickup_count'] = predictions

    # Find the hour with the least predicted pickups
    least_busy_hour = future_data.loc[future_data['predicted_pickup_count'].idxmin(), 'pickup_hour']
    least_pickup_count = future_data['predicted_pickup_count'].min()

    # Return the result
    return jsonify({
        'date': date_str,
        'least_busy_hour': int(least_busy_hour),
        'predicted_pickup_count': int(least_pickup_count)
    })

if __name__ == '__main__':
    app.run()
