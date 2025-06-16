import { Giftcard } from "./giftcard";

export interface GiftcardResponse {
  message?: string;
  remainingBalance?: number;
  giftcard: Giftcard;
}
