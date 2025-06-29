import { Component, DestroyRef, inject, OnInit, signal } from "@angular/core";
import {
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  Validators,
} from "@angular/forms";
import { Router, RouterLink } from "@angular/router";
import { LoginService } from "../services/login.service";
import { CustomUserService } from "../services/customUser.service.";
import { CartService } from "../services/cart.service";
import { forkJoin, of } from "rxjs";
import { catchError } from "rxjs/operators";
import { TranslateModule } from "@ngx-translate/core";
import {MatSnackBar, MatSnackBarModule} from "@angular/material/snack-bar";

import {OrderService} from "../services/order.service";

@Component({
  selector: "app-checkout",
  imports: [ReactiveFormsModule, RouterLink, TranslateModule, MatSnackBarModule],
  templateUrl: "./checkout.component.html",
  standalone: true,
  styleUrl: "./checkout.component.scss",
})
export class CheckoutComponent implements OnInit {
  private router = inject(Router);
  private orderService = inject(OrderService);
  private loginService = inject(LoginService);
  private customUserService = inject(CustomUserService);
  private cartService = inject(CartService);
  protected user = this.customUserService.getUserInfo();
  error = signal("");
  protected loginRequest = false;
  private destroyRef = inject(DestroyRef);

  constructor(private snackBar: MatSnackBar,) {
  }

  protected checkoutForm = new FormGroup({
    firstName: new FormControl("", [
      Validators.required,
      Validators.minLength(2),
    ]),
    lastName: new FormControl("", [
      Validators.required,
      Validators.minLength(2),
    ]),
    infix: new FormControl("", [Validators.minLength(2)]),
    address: new FormControl("", [
      Validators.required,
      Validators.minLength(2),
    ]),
    houseNumber: new FormControl("", [
      Validators.required,
      Validators.minLength(1),
    ]),
    postcode: new FormControl("", [
      Validators.required,
      Validators.minLength(6),
    ]),
    phoneNumber: new FormControl("", [
      Validators.required,
      Validators.pattern("[0-9 ]{9}"),
    ]),
    email: new FormControl("", [Validators.required, Validators.email]),
  });

  get firstName() {
    return this.checkoutForm.get("firstName");
  }
  get lastName() {
    return this.checkoutForm.get("lastName");
  }
  get infix() {
    return this.checkoutForm.get("infix");
  }
  get address() {
    return this.checkoutForm.get("address");
  }
  get houseNumber() {
    return this.checkoutForm.get("houseNumber");
  }
  get postcode() {
    return this.checkoutForm.get("postcode");
  }
  get phoneNumber() {
    return this.checkoutForm.get("phoneNumber");
  }
  get email() {
    return this.checkoutForm.get("email");
  }

  ngOnInit(): void {
    if (this.loginService.isLoggedIn()) {
      const email = this.loginService.getLoggedInEmail();
      if (email) {
        this.checkoutForm.patchValue({ email: email });
      }
    }
  }

  protected onSubmit() {
    if (this.loginService.isLoggedIn()) {
      const userEmail = this.email?.value as string;
      const appliedGiftcardsSignal = this.cartService.getAppliedGiftcards();
      const appliedGiftcards = appliedGiftcardsSignal();
      console.log("Applied giftcards:", appliedGiftcards);

      const subscription = this.customUserService
        .loadUserByEmail(userEmail)
        .subscribe({
          next: (user) => {
            if (appliedGiftcards.length > 0) {
              const giftcardObservables = appliedGiftcards.map((giftcard) =>
                this.cartService.applyGiftcard(giftcard.code).pipe(
                  catchError((err) => {
                    console.error(
                      `Error applying giftcard ${giftcard.code}:`,
                      err
                    );
                    return of(null);
                  })
                )
              );

              forkJoin(giftcardObservables).subscribe({
                next: () => {
                  const currentOrders = this.orderService.getOrders()?.() ?? [];
                  this.cartService.createOrder(user, currentOrders);

                  //alert possible after running "ng add @angular/material" in the frontend terminal and choosing azure/blue theme
                  //(this last part is optional, but since this was chosen for original install, this would be better for consistency)
                  this.snackBar.open(`Order placed`, 'Close', {
                    duration: 3000, // auto-dismiss after 3 seconds
                    verticalPosition: 'top',
                    horizontalPosition: 'center',
                  });
                  this.cartService.createOrder(user, currentOrders);
                  this.router.navigate([`userProfile/${userEmail}`]);
                },
                error: (err) => {
                  console.error("Error applying giftcards:", err);
                  alert("Could not apply one or more gift cards.");
                },
              });
            } else {
              const currentOrder = this.orderService.getOrders()?.() ?? [];
              this.cartService.createOrder(user, currentOrder);

              //alert possible after running "ng add @angular/material" in the frontend terminal and choosing azure/blue theme
              //(this last part is optional, but since this was chosen for original install, this would be better for consistency)
              this.snackBar.open(`Order placed`, 'Close', {
                duration: 3000, // auto-dismiss after 3 seconds
                verticalPosition: 'top',
                horizontalPosition: 'center',
              });
              const currentOrders = this.orderService.getOrders()?.() ?? [];
              this.cartService.createOrder(user, currentOrders);
              this.router.navigate([`userProfile/${userEmail}`]);
            }
          },
          error: (error: Error) => {
            this.error.set(error.message);
          },
        });

      this.destroyRef.onDestroy(() => {
        subscription.unsubscribe();
      });
    } else {
      this.loginRequest = true;
    }

    this.checkoutForm.reset();
  }

  onLoginButton() {
    this.router.navigate(["/login"]);
  }

  onRegisterButton() {
    this.router.navigate(["/register"]);
  }
}
