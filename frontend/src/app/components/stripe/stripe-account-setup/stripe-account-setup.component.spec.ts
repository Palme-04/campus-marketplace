import { ComponentFixture, TestBed } from '@angular/core/testing';

import { StripeAccountSetupComponent } from './stripe-account-setup.component';

describe('StripeAccountSetupComponent', () => {
  let component: StripeAccountSetupComponent;
  let fixture: ComponentFixture<StripeAccountSetupComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StripeAccountSetupComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(StripeAccountSetupComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
