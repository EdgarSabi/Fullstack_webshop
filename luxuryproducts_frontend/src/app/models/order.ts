import {OrderItem} from './orderItem';
import { SimpleUsedGiftcard } from './simple-used-giftcard';
import {OrderItemVariant} from "./orderItemVariant";

export interface Order {
  orderId: number;
  totalPrice: number;
  date: string;
  status: string;
  userId: number;
  orderItems: OrderItem[];
  orderItemVariants?: OrderItemVariant[]
  appliedGiftcardCode?: string | undefined;
  giftcardAmount?: number;
  usedGiftcards?: SimpleUsedGiftcard[];
  retour: boolean;
}