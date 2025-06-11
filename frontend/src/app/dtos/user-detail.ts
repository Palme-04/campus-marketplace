import {UserStatus} from "./user-status";

export interface UserDetail {
  id: number;
  username: string;
  email: string;
  role: string;
  status: UserStatus;
}
