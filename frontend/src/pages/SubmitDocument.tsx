import React, { useState, useEffect } from 'react';
import { 
  Paper, Typography, TextField, Button, Box, Alert, MenuItem, 
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  Chip, CircularProgress, Divider, Dialog, DialogTitle, DialogContent,
  DialogActions
} from '@mui/material';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import api from '../services/api';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import CancelIcon from '@mui/icons-material/Cancel';
import LogoutIcon from '@mui/icons-material/Logout';
import DashboardIcon from '@mui/icons-material/Dashboard';

const SubmitDocument: React.FC = () => {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    documentName: '',
    documentType: 'expense',
    workflowType: 'expense',
    amount: 0,
    initiatedBy: '',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [pendingTasks, setPendingTasks] = useState<any[]>([]);
  const [loadingTasks, setLoadingTasks] = useState(false);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [selectedTask, setSelectedTask] = useState<any>(null);
  const [action, setAction] = useState<'approve' | 'reject'>('approve');
  const [comments, setComments] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const userStr = localStorage.getItem('user');
  const user = userStr ? JSON.parse(userStr) : null;

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    navigate('/login');
  };

  const loadPendingTasks = async () => {
    setLoadingTasks(true);
    try {
      const response = await api.get('/multi-workflows/tasks/pending');
      setPendingTasks(response.data || []);
    } catch (err) {
      console.error('Error:', err);
    } finally {
      setLoadingTasks(false);
    }
  };

  useEffect(() => {
    loadPendingTasks();
    const interval = setInterval(loadPendingTasks, 5000);
    return () => clearInterval(interval);
  }, []);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
    setError(null);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    
    const submitData = {
      ...formData,
      initiatedBy: formData.initiatedBy || user?.email || user?.username || 'anonymous@company.com'
    };
    
    try {
      await api.post('/multi-workflows/start', submitData);
      toast.success('Document submitted!');
      loadPendingTasks();
      setFormData({
        documentName: '',
        documentType: 'expense',
        workflowType: 'expense',
        amount: 0,
        initiatedBy: '',
      });
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to submit');
      toast.error('Submission failed');
    } finally {
      setLoading(false);
    }
  };

  const openDialog = (task: any, actionType: 'approve' | 'reject') => {
    setSelectedTask(task);
    setAction(actionType);
    setComments('');
    setDialogOpen(true);
  };

  const handleAction = async () => {
    if (!selectedTask) return;
    
    setSubmitting(true);
    try {
      if (action === 'approve') {
        await api.post(`/multi-workflows/tasks/${selectedTask.taskId}/approve`, {
          userId: user?.username || 'approver',
          comments: comments || 'Approved'
        });
        toast.success(`Task approved!`);
      } else {
        await api.post(`/multi-workflows/tasks/${selectedTask.taskId}/reject`, {
          userId: user?.username || 'approver',
          comments: comments || 'Rejected'
        });
        toast.success(`Task rejected`);
      }
      setDialogOpen(false);
      loadPendingTasks();
    } catch (err) {
      toast.error(`Failed to ${action} task`);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Box>
      {/* Navigation Buttons */}
      <Paper sx={{ p: 2, mb: 3, display: 'flex', gap: 2, justifyContent: 'center' }}>
        <Button variant="outlined" startIcon={<DashboardIcon />} onClick={() => navigate('/')}>
          Dashboard
        </Button>
        <Button variant="outlined" startIcon={<LogoutIcon />} onClick={handleLogout} sx={{ color: '#f44336' }}>
          Logout
        </Button>
      </Paper>

      {/* Submit Form */}
      <Paper sx={{ p: 4, mb: 4 }}>
        <Typography variant="h4" gutterBottom>Submit Document for Approval</Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
          Fill out the form below. Document will go through: Manager → Director → VP Finance → Finance
        </Typography>

        {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

        <form onSubmit={handleSubmit}>
          <TextField fullWidth label="Document Name" name="documentName" value={formData.documentName} onChange={handleChange} required sx={{ mb: 2 }} />
          <TextField fullWidth select label="Document Type" name="documentType" value={formData.documentType} onChange={handleChange} required sx={{ mb: 2 }}>
            <MenuItem value="expense">Expense</MenuItem>
            <MenuItem value="contract">Contract</MenuItem>
            <MenuItem value="hr">HR Document</MenuItem>
          </TextField>
          <TextField fullWidth label="Amount" name="amount" type="number" value={formData.amount} onChange={handleChange} sx={{ mb: 2 }} />
          <TextField fullWidth label="Submitted By (Email)" name="initiatedBy" type="email" value={formData.initiatedBy} onChange={handleChange} placeholder={user?.email || "your@email.com"} sx={{ mb: 3 }} />
          
          <Box sx={{ display: 'flex', gap: 2, justifyContent: 'flex-end' }}>
            <Button type="submit" variant="contained" disabled={loading}>
              {loading ? 'Submitting...' : 'Submit for Approval'}
            </Button>
          </Box>
        </form>
      </Paper>

      {/* Pending Approvals */}
      <Paper sx={{ p: 4 }}>
        <Typography variant="h5" gutterBottom>
          📋 Pending Approvals ({pendingTasks.filter(t => t.status === 'PENDING').length})
        </Typography>
        <Divider sx={{ mb: 2 }} />

        {loadingTasks ? (
          <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}><CircularProgress /></Box>
        ) : pendingTasks.length === 0 ? (
          <Typography color="text.secondary" sx={{ textAlign: 'center', p: 4 }}>
            No pending approvals. Submit a document to get started!
          </Typography>
        ) : (
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow sx={{ bgcolor: '#f5f5f5' }}>
                  <TableCell><strong>Task</strong></TableCell>
                  <TableCell><strong>Document</strong></TableCell>
                  <TableCell><strong>Level</strong></TableCell>
                  <TableCell><strong>Amount</strong></TableCell>
                  <TableCell><strong>Due Date</strong></TableCell>
                  <TableCell><strong>Actions</strong></TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {pendingTasks.filter(t => t.status === 'PENDING').map((task) => (
                  <TableRow key={task.taskId} hover>
                    <TableCell>{task.name}</TableCell>
                    <TableCell>{task.workflow?.documentName || 'N/A'}</TableCell>
                    <TableCell>Level {task.level}</TableCell>
                    <TableCell>${task.workflow?.amount?.toLocaleString() || 'N/A'}</TableCell>
                    <TableCell>{new Date(task.dueDate).toLocaleDateString()}</TableCell>
                    <TableCell>
                      <Button size="small" variant="contained" color="success" onClick={() => openDialog(task, 'approve')} sx={{ mr: 1 }}>Approve</Button>
                      <Button size="small" variant="contained" color="error" onClick={() => openDialog(task, 'reject')}>Reject</Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        )}
      </Paper>

      {/* Comments Dialog */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>{action === 'approve' ? '✅ Approve Task' : '❌ Reject Task'}</DialogTitle>
        <DialogContent>
          <Box sx={{ mb: 2, p: 2, bgcolor: '#f5f5f5', borderRadius: 1 }}>
            <Typography><strong>Task:</strong> {selectedTask?.name}</Typography>
            <Typography><strong>Document:</strong> {selectedTask?.workflow?.documentName}</Typography>
            <Typography><strong>Amount:</strong> ${selectedTask?.workflow?.amount?.toLocaleString()}</Typography>
          </Box>
          <TextField fullWidth label="Comments" multiline rows={3} value={comments} onChange={(e) => setComments(e.target.value)} placeholder={action === 'approve' ? "Add comments (optional)..." : "Reason for rejection..."} autoFocus />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogOpen(false)}>Cancel</Button>
          <Button onClick={handleAction} variant="contained" color={action === 'approve' ? 'success' : 'error'} disabled={submitting}>
            {submitting ? 'Processing...' : (action === 'approve' ? 'Confirm Approve' : 'Confirm Reject')}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default SubmitDocument;
