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
      default:
        return value;
    }
  }
}
