import {NgModule} from '@angular/core';
import {mapToCanActivate, RouterModule, Routes} from '@angular/router';
// import {HomeComponent} from './components/home/home.component';
import {LandingComponent} from './landing/landing.component';
import {LoginComponent} from './components/login/login.component';
import {AuthGuard} from './guards/auth.guard';
import {MessageComponent} from './components/message/message.component';
import {RegistrationComponent} from "./components/registration/registration.component";
import {ArticleCreateComponent} from "./components/article/article-create/article-create.component";
import {ArticleListComponent} from "./components/article/article-list/article-list.component";
import {WishlistComponent} from "./components/wishlist/wishlist.component";
import {ArticleDetailComponent} from "./components/article/article-detail/article-detail.component";
import {AccountComponent} from "./components/account/account.component";
import {ArticleEditComponent} from "./components/article/article-edit/article-edit.component";
import {AdminUserListComponent} from "./components/admin/admin-user-list/admin-user-list.component";
import {AdminReportListComponent} from "./components/admin/admin-report-list/admin-report-list.component";
import {PasswordResetRequestComponent} from "./components/password-reset-request/password-reset-request.component";
import {ResetPasswordComponent} from "./components/reset-password/reset-password.component";
import {AdminUserDetailComponent} from "./components/admin/admin-user-detail/admin-user-detail.component";
import {AdminArticleDetailComponent} from "./components/admin/admin-article-detail/admin-article-detail.component";

const routes: Routes = [
  {path: '', component: LandingComponent},
  {path: 'login', component: LoginComponent},
  {path: 'registration', component: RegistrationComponent},
  {path: 'message', canActivate: mapToCanActivate([AuthGuard]), component: MessageComponent},
  {path: 'articles/new', canActivate: [AuthGuard], component: ArticleCreateComponent},
  {path: 'articles/:id/edit', canActivate: [AuthGuard], component: ArticleEditComponent},
  {path: 'articles/:id', canActivate: [AuthGuard], component: ArticleDetailComponent},
  {path: 'articles', canActivate: [AuthGuard], component: ArticleListComponent},
  {path: 'wishlist', canActivate: [AuthGuard], component: WishlistComponent},
  {path: 'account/:id', component: AccountComponent},
  {path: 'account', canActivate: mapToCanActivate([AuthGuard]),component: AccountComponent},


  {path: 'admin/users', canActivate: [AuthGuard], component: AdminUserListComponent},
  {path: 'admin/users/:id', canActivate: [AuthGuard], component: AdminUserDetailComponent},
  {path: 'admin/reports', canActivate: [AuthGuard], component: AdminReportListComponent},
  {path: 'admin/articles/:id', canActivate: [AuthGuard], component: AdminArticleDetailComponent},

  {path: 'forgot-password', component: PasswordResetRequestComponent},
  {path: 'reset-password', component: ResetPasswordComponent}
];

@NgModule({
  imports: [RouterModule.forRoot(routes, {useHash: true})],
  exports: [RouterModule]
})
export class AppRoutingModule {
}
