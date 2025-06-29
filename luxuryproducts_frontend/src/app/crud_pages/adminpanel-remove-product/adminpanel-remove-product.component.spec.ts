import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AdminpanelRemoveProductComponent } from './adminpanel-remove-product.component';

describe('AdminpanelRemoveProductComponent', () => {
  let component: AdminpanelRemoveProductComponent;
  let fixture: ComponentFixture<AdminpanelRemoveProductComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdminpanelRemoveProductComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AdminpanelRemoveProductComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
