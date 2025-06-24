import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AdminpanelCreateGiftcardComponent } from './adminpanel-create-giftcard.component';

describe('AdminpanelCreateGiftcardComponent', () => {
  let component: AdminpanelCreateGiftcardComponent;
  let fixture: ComponentFixture<AdminpanelCreateGiftcardComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdminpanelCreateGiftcardComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AdminpanelCreateGiftcardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
