import React from 'react';
import { AppBar, Toolbar, Typography, Tabs, Tab, IconButton, Menu, MenuItem, Box } from '@mui/material';
import { useNavigate, useLocation } from 'react-router-dom';
import AssignmentIcon from '@mui/icons-material/Assignment';
import DashboardIcon from '@mui/icons-material/Dashboard';
import NoteAddIcon from '@mui/icons-material/NoteAdd';
import AccountCircleIcon from '@mui/icons-material/AccountCircle';

const Navbar: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const [anchorEl, setAnchorEl] = React.useState<null | HTMLElement>(null);
  const userStr = localStorage.getItem('user');
  const user = userStr ? JSON.parse(userStr) : null;

  const handleTabChange = (event: React.SyntheticEvent, newValue: string) => {
    navigate(newValue);
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    navigate('/login');
    setAnchorEl(null);
  };

  if (!user) return null;

  return (
    <AppBar position="static" sx={{ backgroundColor: '#1976d2' }}>
      <Toolbar>
        <AssignmentIcon sx={{ mr: 2 }} />
        <Typography variant="h6" sx={{ flexGrow: 1 }}>
          Workflow Approval System
        </Typography>
        
        <Box sx={{ display: 'flex', alignItems: 'center' }}>
          <Tabs value={location.pathname} onChange={handleTabChange} textColor="inherit">
            <Tab label="Dashboard" value="/" icon={<DashboardIcon />} iconPosition="start" />
            <Tab label="Submit Document" value="/submit" icon={<NoteAddIcon />} iconPosition="start" />
            <Tab label="My Approvals" value="/approvals" icon={<AssignmentIcon />} iconPosition="start" />
          </Tabs>
          
          <IconButton color="inherit" onClick={(e) => setAnchorEl(e.currentTarget)} sx={{ ml: 2 }}>
            <AccountCircleIcon />
            <Typography variant="body2" sx={{ ml: 1 }}>{user.username}</Typography>
          </IconButton>
          <Menu anchorEl={anchorEl} open={Boolean(anchorEl)} onClose={() => setAnchorEl(null)}>
            <MenuItem disabled>Role: {user.role}</MenuItem>
            <MenuItem onClick={handleLogout}>Logout</MenuItem>
          </Menu>
        </Box>
      </Toolbar>
    </AppBar>
  );
};

export default Navbar;
