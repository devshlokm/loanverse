export interface Notification {
  notificationId: number;
  userId: number;
  type: string;
  isRead: boolean;
  timeStamp: string;
  messageTitle: string;
  messageBody: string;
  triggerEvent: string;
}
