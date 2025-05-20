import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AccountComponent } from './account.component';
import { of, throwError } from 'rxjs';
import { ReactiveFormsModule, FormsModule, UntypedFormBuilder } from '@angular/forms';
import { UserService } from 'src/app/services/user.service';
import { ArticleService } from 'src/app/services/article.service';
import { WishlistService } from 'src/app/services/wishlist.service';
import { AuthService } from 'src/app/services/auth.service';
import { ToastrService } from 'ngx-toastr';
import { ActivatedRoute } from '@angular/router';

describe('AccountComponent', () => {
  let component: AccountComponent;
  let fixture: ComponentFixture<AccountComponent>;

  // Mock Services
  let mockUserService: any;
  let mockArticleService: any;
  let mockWishlistService: any;
  let mockAuthService: any;
  let mockToastr: any;
  let mockActivatedRoute: any;

  beforeEach(async () => {

    mockUserService = jasmine.createSpyObj('UserService', ['getCurrentUser', 'updateCurrentUser']);
    mockArticleService = jasmine.createSpyObj('ArticleService', ['getAllArticlesFromUser']);
    mockWishlistService = jasmine.createSpyObj('WishlistService', ['addArticleToWishlistById', 'removeArticleFromWishlistById']);
    mockAuthService = jasmine.createSpyObj('AuthService', ['getCurrentUserEmail']);
    mockToastr = jasmine.createSpyObj('ToastrService', ['error']);

    mockActivatedRoute = {
      snapshot: {
        paramMap: {
          get: () => null // simulate own profile
        }
      }
    };

    await TestBed.configureTestingModule({
      imports: [AccountComponent, ReactiveFormsModule, FormsModule],
      providers: [
        UntypedFormBuilder,
        { provide: UserService, useValue: mockUserService },
        { provide: ArticleService, useValue: mockArticleService },
        { provide: WishlistService, useValue: mockWishlistService },
        { provide: AuthService, useValue: mockAuthService },
        { provide: ToastrService, useValue: mockToastr },
        { provide: ActivatedRoute, useValue: mockActivatedRoute }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(AccountComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize user and form in ngOnInit', () => {
    const mockUser = {
      id: '1',
      username: 'testuser',
      email: 'test@example.com',
      firstName: 'Max',
      lastName: 'Mustermann',
      zipCode: '1010',
      city: 'Wien',
      description: 'Kurztext',
      imagePath: 'test.jpg'
    };

    mockUserService.getCurrentUser.and.returnValue(of(mockUser));
    mockAuthService.getCurrentUserEmail.and.returnValue('test@example.com');
    mockArticleService.getAllArticlesFromUser.and.returnValue(of([]));

    fixture.detectChanges(); // calls ngOnInit

    expect(component.accountForm.value.username).toBe('testuser');
    expect(component.previewUrl).toContain('test.jpg');
    expect(component.isOwnProfile).toBeTrue();
  });


  it('should call updateCurrentUser if form is valid', () => {
    component.user = { imagePath: 'existing.jpg' } as any;
    component.accountForm = new UntypedFormBuilder().group({
      username: ['validuser'],
      email: ['valid@example.com'],
      firstName: ['Max'],
      lastName: ['Mustermann'],
      zipCode: ['1010'],
      city: ['Wien'],
      description: ['Kurz']
    });

    mockUserService.updateCurrentUser.and.returnValue(of({ ...component.user }));

    component.saveChanges();

    expect(mockUserService.updateCurrentUser).toHaveBeenCalled();
  });

  it('should show error message on update error', () => {
    component.user = { imagePath: 'old.jpg' } as any;
    component.accountForm = new UntypedFormBuilder().group({
      username: ['validuser'],
      email: ['valid@example.com'],
      firstName: ['Max'],
      lastName: ['Mustermann'],
      zipCode: ['1010'],
      city: ['Wien'],
      description: ['Kurz']
    });

    mockUserService.updateCurrentUser.and.returnValue(throwError(() => ({
      error: 'Edit account failed!'
    })));

    component.saveChanges();

    expect(component.error).toBeTrue();
    expect(component.errorMessage).toBe('Edit account failed!');
    expect(mockToastr.error).toHaveBeenCalledWith('Edit account failed!', 'Update failed');
  });
});
