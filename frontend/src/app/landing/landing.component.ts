import { Component } from '@angular/core';
import { RouterLink } from "@angular/router";
import { AuthService } from '../services/auth.service';
import {NgIf} from "@angular/common";

@Component({
  selector: 'app-landing',
  imports: [RouterLink, NgIf],
  templateUrl: './landing.component.html',
  standalone: true,
  styleUrl: './landing.component.scss'
})
export class LandingComponent {
  constructor(public authService: AuthService) {}
}
