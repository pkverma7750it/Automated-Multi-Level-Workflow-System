import React, { useState } from 'react';

const Login: React.FC = () => {
  const [username, setUsername] = useState('john');
  const [password, setPassword] = useState('password123');

  const handleLogin = async () => {
    const response = await fetch('http://localhost:8080/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    const data = await response.json();
    if (data.token) {
      localStorage.setItem('token', data.token);
      localStorage.setItem('user', JSON.stringify(data));
      window.location.href = '/';
    } else {
      alert('Login failed');
    }
  };

  return (
    <div style={{ 
      display: 'flex', 
      justifyContent: 'center', 
      alignItems: 'center', 
      height: '100vh',
      fontFamily: 'Arial'
    }}>
      <div style={{ 
        padding: '40px', 
        border: '1px solid #ccc', 
        borderRadius: '8px',
        width: '300px'
      }}>
        <h2 style={{ textAlign: 'center' }}>Workflow System</h2>
        <input
          type="text"
          placeholder="Username"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          style={{ width: '100%', padding: '10px', margin: '10px 0' }}
        />
        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          style={{ width: '100%', padding: '10px', margin: '10px 0' }}
        />
        <button 
          onClick={handleLogin}
          style={{ width: '100%', padding: '10px', background: '#1976d2', color: 'white', border: 'none', borderRadius: '4px' }}
        >
          Login
        </button>
        <p style={{ textAlign: 'center', marginTop: '20px', fontSize: '12px', color: '#666' }}>
          Demo: john / password123
        </p>
      </div>
    </div>
  );
};

export default Login;
