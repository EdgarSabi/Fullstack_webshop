import {ProductCategory} from './productCategory';
import {ProductSpecifications} from './productSpecifications';
import {OrderItem} from './orderItem';
import {ImageUrl} from './imageUrl';
import {Variant} from "./variant";

export interface Product{
  productId?: number;
  name: string;
  manufacturer_code: string;
  price: number;
  description: string;
  brand: string;
  warranty: string;
  amount: number;
  productCategory?: ProductCategory;
  productSpecifications?: ProductSpecifications[];
  orderItems?: OrderItem[];
  variants?: Variant[];
  imageUrls?: ImageUrl[];
  isGiftcard?: boolean;
  // Additional properties for form handling
  categoryId?: number;
  productSpecificationsDTO?: any[];
  imageUrlDTO?: any[];
}
