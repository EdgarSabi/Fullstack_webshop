import { User } from "./customUser";
import { Product } from "./product";

export interface Giftcard {
  id: number;
  code: string;
  originalAmount: number;
  currentBalance: number;
  expiryDate: string; 
  active: boolean;
  product?: Product;   
  owner?: User; 
  cardUser?: User;
}
