import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AdminpanelUpdateGiftcardComponent } from './adminpanel-update-giftcard.component';

describe('AdminpanelUpdateGiftcardComponent', () => {
  let component: AdminpanelUpdateGiftcardComponent;
  let fixture: ComponentFixture<AdminpanelUpdateGiftcardComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdminpanelUpdateGiftcardComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AdminpanelUpdateGiftcardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
