import {CanMatchFn, RedirectCommand, Router, Routes} from '@angular/router';
import {HomeComponent} from './home/home.component';
import {AllProductsComponent} from './pages/all-products/all-products.component';
import {CartComponent} from './shopping-cart/cart/cart.component';
import {CheckoutComponent} from './checkout/checkout.component';
import {LoginComponent} from './user/login/login.component';
import {UserProfileComponent} from './user/user-profile/user-profile.component';
import {inject} from '@angular/core';
import {LoginService} from './services/login.service';
import {ProductDetailComponent} from './products/product-detail/product-detail.component';
import {ProductsByCategoryComponent} from './categories/products-by-category/products-by-category.component';
import {RegisterComponent} from './user/register/register.component';
import { MyGiftcardsComponent } from './giftcards/my-giftcards/my-giftcards.component';
import { UserAuthGuard } from './guards/user-auth.guard';
import { AdminAuthGuard } from './guards/admin-auth-guard.service';
import { AdminComponent } from './admin/admin.component';
import { AddProductComponent } from './admin/add-product/add-product.component';
import {AdminpanelComponent} from "./adminpanel/adminpanel.component";
import {AdminpanelAllProductsComponent} from "./pages/adminpanel-all-products/adminpanel-all-products.component";
import {
  AdminpanelProductDetailComponent
} from "./products/adminpanel-product-detail/adminpanel-product-detail.component";
import {
  AdminpanelCreateProductComponent
} from "./crud_pages/adminpanel-create-product/adminpanel-create-product.component";
import {
  AdminpanelCreateVariantComponent
} from "./crud_pages/adminpanel-create-variant/adminpanel-create-variant.component";
import {
  AdminpanelUpdateProductComponent
} from "./crud_pages/adminpanel-update-product/adminpanel-update-product.component";
import {
  AdminpanelRequestProductComponent
} from "./crud_pages/adminpanel-request-product/adminpanel-request-product.component";
import {
  AdminpanelRequestVariantComponent
} from "./crud_pages/adminpanel-request-variant/adminpanel-request-variant.component";
import {
  AdminpanelUpdateVariantComponent
} from "./crud_pages/adminpanel-update-variant/adminpanel-update-variant.component";
import {lastValueFrom, of} from "rxjs";
import {catchError} from "rxjs/operators";
import { EditProductComponent } from './admin/edit-product/edit-product.component';
import { RemoveProductComponent } from './admin/remove-product/remove-product.component';


// const canAccessUserProfile: CanMatchFn = (route, segments) => {
//   const router = inject(Router)
//   const loginService = inject(LoginService)
//   if(loginService.isLoggedIn()){
//     return true;
//   }
//   return new RedirectCommand(router.parseUrl("/"))
// }

const canAccessUserProfile: CanMatchFn = async (route, segments) => {
  const router = inject(Router);
  const loginService = inject(LoginService);
  const token = loginService.getAuthToken();

  if (!token) {
    return new RedirectCommand(router.parseUrl('/'));
  }

  const tokenData = loginService.decodeToken(token);
  const currentTime = Math.floor(Date.now() / 1000);

  if (tokenData.exp > currentTime) {
    return true;
  }

  try {
    await lastValueFrom(
        loginService.refreshAccessToken().pipe(
            catchError(() => {
              loginService.logout();
              return of(null);
            })
        )
    );

    if (loginService.isLoggedIn()) {
      return true;
    }

    return new RedirectCommand(router.parseUrl('/'));
  } catch {
    return new RedirectCommand(router.parseUrl('/'));
  }
};

export const routes: Routes = [
  {
    path: 'admin',
    component: AdminComponent,
    children: [
      { path: 'add-product', component: AddProductComponent },
      { path: 'edit-product', component: EditProductComponent },
      { path: 'remove-product', component: RemoveProductComponent }
    ],
    canActivate: [AdminAuthGuard]
  },
  {
    path: "my-giftcards",
    component: MyGiftcardsComponent,
  },
  {
    path: "",
    component: HomeComponent,
  },
  {
    path: 'products',
    component: AllProductsComponent,
  },
  {
    path: 'products/:id',
    component: ProductDetailComponent,
  },
  {
    path: 'category/:categoryId',
    component: ProductsByCategoryComponent
  },
  {
    path: "login",
    component: LoginComponent,
  },
  {
    path: 'cart',
    component: CartComponent,
  },
  {
    path: 'checkout',
    component: CheckoutComponent,
  },
  {
    path: 'userProfile/:email',
    canMatch: [canAccessUserProfile],
    component: UserProfileComponent,
    canActivate: [UserAuthGuard]
  },
  {
    path: 'register',
    component: RegisterComponent,
  },
  {
    path: 'adminpanel',
    component: AdminpanelComponent,
  },
  {
    path: 'adminpanel_products',
    component: AdminpanelAllProductsComponent,
  },
  {
    path: 'adminpanel_products/:productId',
    component: AdminpanelProductDetailComponent,
  },
  {
    path: 'create-product',
    component: AdminpanelCreateProductComponent,
  },
  {
    path: 'update-product',
    component: AdminpanelUpdateProductComponent,
  },
  {
    path: 'request-product-for-updating',
    component: AdminpanelRequestProductComponent,
  },
  {
    path: 'create-variant',
    component: AdminpanelCreateVariantComponent,
  },
  {
    path: 'update-variant',
    component: AdminpanelUpdateVariantComponent,
  },
  {
    path: 'request-variant-for-updating',
    component: AdminpanelRequestVariantComponent,
  }
];
