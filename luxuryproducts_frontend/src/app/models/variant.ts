import {Product} from './product';

export interface Variant {
    variantId?: number;
    sku: string;
    price: number;
    currency: string;
    stock: number;
    product?: Product;
    productId: number;
    // attributes: {[key: string] : string;}
    // attributes: Map<string, string[]>;
    attributes: { [key: string]: string[] };
}