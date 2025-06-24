import { Pipe, PipeTransform } from '@angular/core';
import {ArticleCategory} from "../dtos/article-category";

@Pipe({
  name: 'categoryLabel',
  standalone: true
})
export class CategoryLabelPipe implements PipeTransform {
  transform(value: ArticleCategory | string): string {
    switch (value) {
      case ArticleCategory.LECTURESCRIPTCOPIES:
        return 'Lecture Script Copies';
      case ArticleCategory.ALGEBRABOOKS:
        return 'Algebra Books';
      case ArticleCategory.NOTSPECIFIED:
        return 'Uncategorized';
      case ArticleCategory.ARCHITECTURE:
        return 'Architecture';
      case ArticleCategory.CIVIL_ENGINEERING:
        return 'Civil Engineering';
      case ArticleCategory.ELECTRICAL_ENGINEERING:
        return 'Electrical Engineering';
      case ArticleCategory.GEODESY_AND_GEOINFORMATION:
        return 'Geodesy and Geoinformation';
      case ArticleCategory.COMPUTER_SCIENCES:
        return 'Computer Sciences';
      case ArticleCategory.COMPUTER_SCIENCE_MANAGEMENT:
        return 'Computer Science Management';
      case ArticleCategory.TEACHER_TRAINING:
        return 'Teacher Training';
      case ArticleCategory.MECHANICAL_ENGINEERING:
        return 'Mechanical Engineering';
      case ArticleCategory.SPATIAL_PLANNING:
        return 'Spatial Planning';
      case ArticleCategory.TECHNICAL_CHEMISTRY:
        return 'Technical Chemistry';
      case ArticleCategory.TECHNICAL_MATHEMATICS:
        return 'Technical Mathematics';
      case ArticleCategory.TECHNICAL_PHYSICS:
        return 'Technical Physics';
      case ArticleCategory.CHEMICAL_AND_PROCESS_ENGINEERING:
        return 'Chemical and Process Engineering';
      case ArticleCategory.BUSINESS_INFORMATICS:
        return 'Business Informatics';
      case ArticleCategory.MECHANICAL_ENGINEERING_ECONOMICS:
        return 'Mechanical Engineering Economics';
      default:
        return value;
    }
  }
}
