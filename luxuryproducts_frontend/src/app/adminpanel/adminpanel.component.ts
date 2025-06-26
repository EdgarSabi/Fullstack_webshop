import { Component } from '@angular/core';
import {AdminpanelAllProductsComponent} from "../pages/adminpanel-all-products/adminpanel-all-products.component";

@Component({
  selector: 'app-adminpanel',
  imports: [
    AdminpanelAllProductsComponent
  ],
  templateUrl: './adminpanel.component.html',
  styleUrl: './adminpanel.component.scss'
})
export class AdminpanelComponent {

}
