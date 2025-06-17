import { Component } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ProductService } from '../../services/product.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-add-product',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './add-product.component.html',
  styleUrl: './add-product.component.scss'
})
export class AddProductComponent {
  productForm: FormGroup;
  submitting = false;
  successMessage = '';
  errorMessage = '';

  constructor(private fb: FormBuilder, private productService: ProductService) {
    this.productForm = this.fb.group({
      name: ['', Validators.required],
      manufacturer_code: ['', Validators.required],
      price: [null, [Validators.required, Validators.min(0)]],
      description: [''],
      brand: [''],
      warranty: [''],
      amount: [0, [Validators.required, Validators.min(0)]],
      categoryId: [null, Validators.required],
      isGiftcard: [false],
      productSpecificationsDTO: this.fb.array([]),
      imageUrlDTO: this.fb.array([])
    });
  }

  get specs(): FormArray {
    return this.productForm.get('productSpecificationsDTO') as FormArray;
  }

  get images(): FormArray {
    return this.productForm.get('imageUrlDTO') as FormArray;
  }

  addSpec() {
    this.specs.push(this.fb.group({
      name: ['', Validators.required],
      value: ['', Validators.required]
    }));
  }

  removeSpec(index: number) {
    this.specs.removeAt(index);
  }

  addImage() {
    this.images.push(this.fb.group({
      imageUrl: ['', Validators.required]
    }));
  }

  removeImage(index: number) {
    this.images.removeAt(index);
  }

  onSubmit() {
    if (this.productForm.invalid) return;

    this.submitting = true;
    this.successMessage = '';
    this.errorMessage = '';

    this.productService.createProduct(this.productForm.value).subscribe({
      next: () => {
        this.successMessage = 'Product succesvol toegevoegd!';
        this.productForm.reset();
        this.specs.clear();
        this.images.clear();
      },
      error: err => {
        this.errorMessage = 'Er is iets misgegaan bij het toevoegen van het product.';
        console.error(err);
      },
      complete: () => this.submitting = false
    });
  }
}