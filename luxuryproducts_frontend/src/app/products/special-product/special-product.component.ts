import { Component } from '@angular/core';
import {RouterLink} from "@angular/router";
import {TranslatePipe} from "@ngx-translate/core";

@Component({
  selector: 'app-special-product',
  imports: [
    RouterLink,
    TranslatePipe
  ],
  templateUrl: './special-product.component.html',
  standalone: true,
  styleUrl: './special-product.component.scss'
})
export class SpecialProductComponent {

}
