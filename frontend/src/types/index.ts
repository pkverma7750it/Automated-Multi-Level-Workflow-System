export interface Workflow {
  id: number;
  documentName: string;
  documentType: string;
  status: string;
  initiatedBy: string;
  workflowType: string;
  amount: number;
  currentLevel: number;
  totalLevels: number;
  startedAt: string;
  completedAt: string | null;
  tasks: Task[];
}

export interface Task {
  id: number;
  taskId: string;
  name: string;
  status: string;
  assignee: string;
  approverRole: string;
  level: number;
  amount: number;
  dueDate: string;
  approvedBy: string;
  approvedAt: string;
  comments: string;
  workflow?: Workflow;
}

export interface WorkflowType {
  types: string[];
  description: Record<string, string>;
}

export interface CreateWorkflowRequest {
  documentName: string;
  documentType: string;
  workflowType: string;
  amount: number;
  initiatedBy: string;
}

export interface ApprovalRequest {
  userId: string;
  comments: string;
}
