import {OrderItem} from './orderItem';
import { SimpleUsedGiftcard } from './simple-used-giftcard';


export interface Order {
  orderId?: number;
  totalPrice: number;
  date: string;
  status: string;
  userId: number;
  orderItems?: OrderItem[];
  appliedGiftcardCode?: string | undefined;
  giftcardAmount?: number;
  usedGiftcards?: SimpleUsedGiftcard[];
}