import { Component, Input, OnInit } from '@angular/core';
import { AuthService } from 'src/app/auth/auth.service';
import { DocumentFullDTO } from '../document.service';
import { DocumentCommentDTO, DocumentCommentFilter, DocumentCommentParams, DocumentCommentService } from './document-comment.service';

@Component({
  selector: 'app-document-comment',
  templateUrl: './document-comment.component.html',
  providers: []
})
export class DocumentCommentComponent implements OnInit {

  @Input() document: DocumentFullDTO;

  comments: DocumentCommentDTO[] = [];
  comment = "";
  commentAnswer = "";

  loading = false;

  constructor(
    private documentCommentService: DocumentCommentService,
    private authService: AuthService
  ) { }

  ngOnInit(): void {
    this.list();
  }

  list() {
    const filters: DocumentCommentFilter = {
      documentId: this.document?.id
    };

    this.loading = true;
    this.documentCommentService.listFirstLevel(filters)
      .subscribe(
        (comments) => {
          this.comments = comments.map((comment, index) => {
            return {
              ...comment,
              replyExpand: false
            }
          });
          this.loading = false;
        },
        () => {
          this.loading = false;
        }
      );
  }

  addComment() {
    if (this.comment == "") {
      return;
    }
    const params = {
      comment: this.comment,
      documentId: this.document?.id
    };

    this.loading = true;
    this.submitComment(params);
  }

  addCommentAnswer(commentAnsweredId: number) {
    if (this.commentAnswer == "") {
      return;
    }
    const params = {
      comment: this.commentAnswer,
      documentId: this.document?.id,
      commentAnsweredId: commentAnsweredId
    };

    this.loading = true;
    this.submitComment(params);
  }

  submitComment(params: DocumentCommentParams) {
    this.documentCommentService.create(params)
    .subscribe(
      (comment) => {
        this.comment = "";
        this.commentAnswer = "";
        this.list();
        this.loading = false;
      },
      () => {
        this.loading = false;
      }
    );
  }

  answerComment(item: DocumentCommentDTO) {
    this.commentAnswer = "";
    this.comments = this.comments.map((comment, index) => {
      return {
        ...comment,
        replyExpand: item.id !== comment.id ? false : !item.replyExpand
      }
      
    });
  }
}
