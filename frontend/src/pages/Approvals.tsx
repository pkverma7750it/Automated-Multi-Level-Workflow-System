import React, { useEffect, useState } from 'react';
import {
  Paper, Typography, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, Button, Chip, Box, CircularProgress, Alert,
  Dialog, DialogTitle, DialogContent, DialogActions, TextField
} from '@mui/material';
import axios from 'axios';
import toast from 'react-hot-toast';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import CancelIcon from '@mui/icons-material/Cancel';
import RefreshIcon from '@mui/icons-material/Refresh';

interface Task {
  id: number;
  taskId: string;
  name: string;
  status: string;
  assignee: string;
  approverRole: string;
  level: number;
  amount: number;
  dueDate: string;
  workflow?: {
    id: number;
    documentName: string;
    documentType: string;
    amount: number;
    initiatedBy: string;
    status: string;
  };
}

const Approvals: React.FC = () => {
  const [tasks, setTasks] = useState<Task[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [selectedTask, setSelectedTask] = useState<Task | null>(null);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [action, setAction] = useState<'approve' | 'reject'>('approve');
  const [comments, setComments] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    loadTasks();
    const interval = setInterval(loadTasks, 5000);
    return () => clearInterval(interval);
  }, []);

  const loadTasks = async () => {
    try {
      setError(null);
      const response = await axios.get('http://localhost:8080/api/multi-workflows/tasks/pending');
      const pendingTasks = response.data.filter((task: Task) => task.status === 'PENDING');
      setTasks(pendingTasks);
    } catch (error: any) {
      console.error('Error loading tasks:', error);
      setError(error.message);
    } finally {
      setLoading(false);
    }
  };

  const openDialog = (task: Task, actionType: 'approve' | 'reject') => {
    setSelectedTask(task);
    setAction(actionType);
    setComments('');
    setDialogOpen(true);
  };

  const handleSubmit = async () => {
    if (!selectedTask) return;
    
    setSubmitting(true);
    try {
      if (action === 'approve') {
        const response = await axios.post(`http://localhost:8080/api/multi-workflows/tasks/${selectedTask.taskId}/approve`, {
          userId: selectedTask.assignee || 'approver@company.com',
          comments: comments || 'Approved'
        });
        console.log('Approve response:', response.data);
        toast.success(`Task "${selectedTask.name}" approved!`);
      } else {
        const response = await axios.post(`http://localhost:8080/api/multi-workflows/tasks/${selectedTask.taskId}/reject`, {
          userId: selectedTask.assignee || 'approver@company.com',
          comments: comments || 'Rejected'
        });
        console.log('Reject response:', response.data);
        toast.success(`Task "${selectedTask.name}" rejected`);
      }
      setDialogOpen(false);
      // Wait a moment then refresh
      setTimeout(() => loadTasks(), 500);
    } catch (error: any) {
      console.error('Error:', error);
      toast.error(error.response?.data?.message || 'Failed to process task');
    } finally {
      setSubmitting(false);
    }
  };

  const handleRefresh = () => {
    loadTasks();
    toast.success('Refreshing...');
  };

  if (loading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}>
        <CircularProgress />
      </Box>
    );
  }

  return (
    <div>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
        <Typography variant="h4">
          My Approvals ({tasks.length} pending)
        </Typography>
        <Button variant="outlined" startIcon={<RefreshIcon />} onClick={handleRefresh}>
          Refresh
        </Button>
      </Box>

      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      {tasks.length === 0 ? (
        <Paper sx={{ p: 4, textAlign: 'center' }}>
          <Typography variant="h6" color="text.secondary">No pending approvals ✅</Typography>
        </Paper>
      ) : (
        <TableContainer component={Paper}>
          <Table>
            <TableHead>
              <TableRow sx={{ backgroundColor: '#f5f5f5' }}>
                <TableCell><strong>Task Name</strong></TableCell>
                <TableCell><strong>Document</strong></TableCell>
                <TableCell><strong>Level</strong></TableCell>
                <TableCell><strong>Amount</strong></TableCell>
                <TableCell><strong>Assignee</strong></TableCell>
                <TableCell><strong>Due Date</strong></TableCell>
                <TableCell><strong>Actions</strong></TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {tasks.map((task) => (
                <TableRow key={task.taskId} hover>
                  <TableCell>{task.name}</TableCell>
                  <TableCell>{task.workflow?.documentName || 'N/A'}</TableCell>
                  <TableCell>Level {task.level}</TableCell>
                  <TableCell>${task.workflow?.amount?.toLocaleString() || 'N/A'}</TableCell>
                  <TableCell>{task.assignee}</TableCell>
                  <TableCell>{new Date(task.dueDate).toLocaleDateString()}</TableCell>
                  <TableCell>
                    <Button
                      size="small"
                      variant="contained"
                      color="success"
                      onClick={() => openDialog(task, 'approve')}
                      startIcon={<CheckCircleIcon />}
                      sx={{ mr: 1 }}
                    >
                      Approve
                    </Button>
                    <Button
                      size="small"
                      variant="contained"
                      color="error"
                      onClick={() => openDialog(task, 'reject')}
                      startIcon={<CancelIcon />}
                    >
                      Reject
                    </Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}

      {/* Approval/Rejection Dialog */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>
          {action === 'approve' ? 'Approve Task' : 'Reject Task'}
        </DialogTitle>
        <DialogContent>
          <Box sx={{ mb: 2, p: 2, bgcolor: '#f5f5f5', borderRadius: 1 }}>
            <Typography variant="body2"><strong>Task:</strong> {selectedTask?.name}</Typography>
            <Typography variant="body2"><strong>Document:</strong> {selectedTask?.workflow?.documentName}</Typography>
            <Typography variant="body2"><strong>Amount:</strong> ${selectedTask?.workflow?.amount?.toLocaleString()}</Typography>
            <Typography variant="body2"><strong>Assignee:</strong> {selectedTask?.assignee}</Typography>
          </Box>
          <TextField
            fullWidth
            label="Comments"
            multiline
            rows={3}
            value={comments}
            onChange={(e) => setComments(e.target.value)}
            placeholder={action === 'approve' ? "Add approval comments (optional)..." : "Reason for rejection (optional)..."}
            sx={{ mt: 1 }}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogOpen(false)}>Cancel</Button>
          <Button 
            onClick={handleSubmit} 
            variant="contained" 
            color={action === 'approve' ? 'success' : 'error'}
            disabled={submitting}
          >
            {submitting ? 'Processing...' : (action === 'approve' ? 'Confirm Approve' : 'Confirm Reject')}
          </Button>
        </DialogActions>
      </Dialog>
    </div>
  );
};

export default Approvals;
