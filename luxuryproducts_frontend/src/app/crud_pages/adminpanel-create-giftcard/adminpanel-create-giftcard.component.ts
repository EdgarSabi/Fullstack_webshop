import { Component, OnInit, inject } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { LoginService } from '../../services/login.service';
import { CustomUserService } from '../../services/customUser.service.';
import { environment } from '../../../environments/environment';
import { TranslateService, TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-adminpanel-create-giftcard',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    TranslateModule
  ],
  templateUrl: './adminpanel-create-giftcard.component.html',
  styleUrl: './adminpanel-create-giftcard.component.scss'
})
export class AdminpanelCreateGiftcardComponent implements OnInit {
  giftcardForm: FormGroup;
  loading = false;
  error = '';
  success = '';

  private formBuilder = inject(FormBuilder);
  private http = inject(HttpClient);
  private router = inject(Router);
  private loginService = inject(LoginService);
  private customUserService = inject(CustomUserService);
  private location = inject(Location);
  private translateService = inject(TranslateService);

  constructor() {
    this.giftcardForm = this.formBuilder.group({
      name: ['Giftcard €.....', Validators.required],
      description: ['Digitale cadeaubon ter waarde van €.....', Validators.required],
      price: ['', [Validators.required, Validators.min(0)]],
      brand: ['Luxury Products Holding', Validators.required],
      warranty: ['2 jaar'],
      amount: [9999, [Validators.required, Validators.min(1)]],
      imageUrl: ['https://i.ibb.co/j990fn7P/LegeGC.png']
    });
  }

  ngOnInit(): void {

  }

  onSubmit(): void {
    if (this.giftcardForm.invalid) {
      return;
    }

    this.loading = true;
    this.error = '';
    this.success = '';

    const formData = this.giftcardForm.value;

    const name = formData.name || 'Giftcard €.....';
    const description = formData.description || 'Digitale cadeaubon ter waarde van €.....';
    const brand = formData.brand || 'Luxury Products Holding';
    const warranty = formData.warranty || '2 jaar';
    const amount = formData.amount || 9999;
    const imageUrl = formData.imageUrl || 'https://i.ibb.co/j990fn7P/LegeGC.png';

    const giftcardData = {
      name: name,
      description: description,
      price: formData.price, 
      brand: brand,
      warranty: warranty,
      amount: amount,
      imageUrlDTO: imageUrl ? [{ imageUrl: imageUrl }] : []
    };

    console.log('[DEBUG_LOG] Creating gift card with data:', giftcardData);

    if (!this.loginService.isAdmin()()) {
      this.error = 'You must be an admin to create gift cards';
      this.loading = false;
      return;
    }

    this.http.post(`${environment.apiUrl}/giftcards/create-product`, giftcardData)
      .subscribe({
        next: (response) => {
          console.log('[DEBUG_LOG] Gift card created successfully:', response);
          this.loading = false;
          this.translateService.get('create-giftcard.success').subscribe((res: string) => {
            this.success = res;
          });
          this.giftcardForm.reset();
          this.giftcardForm.patchValue({
            amount: 9999,
            name: 'Giftcard €.....',
            description: 'Digitale cadeaubon ter waarde van €.....',
            brand: 'Luxury Products Holding',
            warranty: '2 jaar',
            imageUrl: 'https://i.ibb.co/j990fn7P/LegeGC.png'
          });
        },
        error: (error) => {
          console.error('[DEBUG_LOG] Error creating gift card:', error);
          this.loading = false;
          this.error = error.error?.message || 'An error occurred while creating the gift card';
        }
      });
  }

  goBack(): void {
    this.location.back();
  }
}
