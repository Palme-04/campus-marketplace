import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RefreshAccountOnboardingLinkComponent } from './refresh-account-onboarding-link.component';

describe('RefreshAccountOnboardingLinkComponent', () => {
  let component: RefreshAccountOnboardingLinkComponent;
  let fixture: ComponentFixture<RefreshAccountOnboardingLinkComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RefreshAccountOnboardingLinkComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RefreshAccountOnboardingLinkComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
