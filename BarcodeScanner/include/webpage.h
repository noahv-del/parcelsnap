#ifndef WEBPAGE_H
#define WEBPAGE_H

const char loginPage[] = R"(
<!DOCTYPE html>
<html>
<head>
    <title>Barcode Scanner Setup</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <style>
        :root {
            --primary: #2563eb;
            --primary-dark: #1d4ed8;
            --background: #f8fafc;
            --text: #1e293b;
        }
        
        body {
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
            margin: 0;
            padding: 20px;
            background: var(--background);
            color: var(--text);
            line-height: 1.5;
        }
        
        .container {
            max-width: 400px;
            margin: 40px auto;
            padding: 32px;
            background: white;
            border-radius: 12px;
            box-shadow: 0 4px 6px -1px rgb(0 0 0 / 0.1);
        }
        
        h2 {
            margin: 0 0 24px 0;
            color: var(--text);
            font-size: 24px;
            font-weight: 600;
        }
        
        .form-group {
            margin-bottom: 20px;
        }
        
        label {
            display: block;
            margin-bottom: 8px;
            font-weight: 500;
            color: var(--text);
        }
        
        input {
            width: 100%;
            padding: 8px 12px;
            border: 1px solid #e2e8f0;
            border-radius: 6px;
            font-size: 16px;
            transition: border-color 0.15s ease;
            box-sizing: border-box;
        }
        
        input:focus {
            outline: none;
            border-color: var(--primary);
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
        }
        
        button {
            width: 100%;
            padding: 12px;
            background: var(--primary);
            color: white;
            border: none;
            border-radius: 6px;
            font-size: 16px;
            font-weight: 500;
            cursor: pointer;
            transition: background-color 0.15s ease;
        }
        
        button:hover {
            background: var(--primary-dark);
        }
        
        .status {
            margin-top: 16px;
            padding: 12px;
            background: #f1f5f9;
            border-radius: 6px;
            font-size: 14px;
        }
    </style>
</head>
<body>
    <div class="container">
        <h2>Barcode Scanner Setup</h2>
        <form method="POST" action="/setcreds">
            <div class="form-group">
                <label for="username">Username</label>
                <input type="text" id="username" name="username" required>
            </div>
            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" required>
            </div>
            <button type="submit">Save Credentials</button>
        </form>
    </div>
</body>
</html>
)";

const char successPage[] = R"(
<!DOCTYPE html>
<html>
<head>
    <title>Success</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <style>
        body { 
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; 
            margin: 0; 
            padding: 20px; 
            background: #f8fafc; 
            color: #1e293b; 
            line-height: 1.5; 
        }
        .container { 
            max-width: 400px; 
            margin: 40px auto; 
            padding: 32px; 
            background: white; 
            border-radius: 12px; 
            box-shadow: 0 4px 6px -1px rgb(0 0 0 / 0.1); 
            text-align: center; 
        }
        h2 { 
            margin: 0 0 16px 0; 
            color: #1e293b; 
            font-size: 24px; 
            font-weight: 600; 
        }
        a { 
            color: #2563eb; 
            text-decoration: none; 
        } 
        a:hover { 
            text-decoration: underline; 
        }
    </style>
</head>
<body>
    <div class="container">
        <h2>Credentials Saved!</h2>
        <p>Your authentication details have been updated.</p>
        <p><a href="/">Return to Setup</a></p>
    </div>
</body>
</html>
)";

#endif