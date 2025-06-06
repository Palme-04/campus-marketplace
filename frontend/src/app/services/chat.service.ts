// chat.service.ts
import { Injectable } from '@angular/core';
import { Client, IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { environment } from '../../environments/environment';

// models/chat-message.model.ts
export interface ChatMessage {
  senderId: number;
  recipientId: number;
  articleId: number;
  content: string;
  timestamp?: string;
}


@Injectable({ providedIn: 'root' })
export class ChatService {
  private stompClient: Client;

  constructor() {
    this.stompClient = new Client({
      brokerURL: undefined, // we use SockJS
      webSocketFactory: () => new SockJS(`${environment.backendUrl}/chat-websocket`),
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });
  }

  connect(userId: number, articleId: number, onMessage: (msg: ChatMessage) => void): void {
    this.stompClient.onConnect = () => {
      this.stompClient.subscribe(
        `/topic/chat/${userId}/${articleId}`,
        (message: IMessage) => {
          const msg: ChatMessage = JSON.parse(message.body);
          console.log('Subscribed to', `/topic/chat/${userId}/${articleId}`);
          console.log('Received message:', message.body);
          onMessage(msg);
        }

      );
    };

    this.stompClient.activate();
  }


  sendMessage(msg: ChatMessage): void {
    if (this.stompClient && this.stompClient.connected) {
      this.stompClient.publish({
        destination: '/app/chat.send',
        body: JSON.stringify(msg)
      });
    }
  }
}
