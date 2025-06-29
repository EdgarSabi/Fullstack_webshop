import {Variant} from "./variant";

export interface OrderItemVariant {
    orderItemId: number;
    quantity: number;
    variantId: number;
    subtotal: number;
    variant?: Variant;
}
