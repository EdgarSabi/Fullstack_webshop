import { Giftcard } from "./giftcard";
import { Order } from "./order";

export interface UsedGiftcard {
  id: number;
  giftcard: Giftcard;
  order: Order;
  amountUsed: number;
}