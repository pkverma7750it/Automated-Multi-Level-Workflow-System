import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Grid, Card, CardContent, Typography, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow, Paper, Chip, CircularProgress, Box, Button
} from '@mui/material';
import NoteAddIcon from '@mui/icons-material/NoteAdd';
import AssignmentIcon from '@mui/icons-material/Assignment';
import LogoutIcon from '@mui/icons-material/Logout';
import api from '../services/api';

const Dashboard: React.FC = () => {
  const navigate = useNavigate();
  const [workflows, setWorkflows] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadWorkflows();
  }, []);

  const loadWorkflows = async () => {
    try {
      const response = await api.get('/multi-workflows');
      setWorkflows(response.data || []);
    } catch (error) {
      console.error('Error:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    navigate('/login');
  };

  if (loading) {
    return <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}><CircularProgress /></Box>;
  }

  const stats = {
    total: workflows.length,
    inProgress: workflows.filter((w: any) => w.status === 'IN_PROGRESS').length,
    completed: workflows.filter((w: any) => w.status === 'APPROVED').length,
    rejected: workflows.filter((w: any) => w.status === 'REJECTED').length,
  };

  return (
    <div>
      {/* Navigation Buttons */}
      <Paper sx={{ p: 2, mb: 3, display: 'flex', gap: 2, justifyContent: 'center', alignItems: 'center' }}>
        <Button 
          variant="contained" 
          startIcon={<AssignmentIcon />}
          onClick={() => navigate('/approvals')}
          sx={{ backgroundColor: '#ff9800' }}
        >
          My Approvals
        </Button>
        <Button 
          variant="contained" 
          startIcon={<NoteAddIcon />}
          onClick={() => navigate('/submit')}
          sx={{ backgroundColor: '#4caf50' }}
        >
          Submit Document
        </Button>
        <Button 
          variant="outlined" 
          startIcon={<LogoutIcon />}
          onClick={handleLogout}
          sx={{ color: '#f44336', borderColor: '#f44336' }}
        >
          Logout
        </Button>
      </Paper>

      <Typography variant="h4" gutterBottom>Dashboard</Typography>
      
      <Grid container spacing={3} sx={{ mb: 4 }}>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <Card><CardContent><Typography color="textSecondary">Total</Typography><Typography variant="h3">{stats.total}</Typography></CardContent></Card>
        </Grid>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <Card><CardContent><Typography color="textSecondary">In Progress</Typography><Typography variant="h3" color="warning.main">{stats.inProgress}</Typography></CardContent></Card>
        </Grid>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <Card><CardContent><Typography color="textSecondary">Approved</Typography><Typography variant="h3" color="success.main">{stats.completed}</Typography></CardContent></Card>
        </Grid>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <Card><CardContent><Typography color="textSecondary">Rejected</Typography><Typography variant="h3" color="error.main">{stats.rejected}</Typography></CardContent></Card>
        </Grid>
      </Grid>

      <Typography variant="h5" gutterBottom>Recent Workflows</Typography>
      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>ID</TableCell><TableCell>Document</TableCell><TableCell>Amount</TableCell><TableCell>Status</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {workflows.slice(0, 10).map((w: any) => (
              <TableRow key={w.id}>
                <TableCell>{w.id}</TableCell>
                <TableCell>{w.documentName}</TableCell>
                <TableCell>${w.amount?.toLocaleString() || 'N/A'}</TableCell>
                <TableCell><Chip label={w.status} color={w.status === 'APPROVED' ? 'success' : w.status === 'REJECTED' ? 'error' : 'warning'} size="small" /></TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>
    </div>
  );
};

export default Dashboard;
