import { Injectable } from '@angular/core';
import { Client, IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { environment } from '../../environments/environment';

export type ChatMessageType = 'TEXT' | 'OFFER' | 'OFFER_ACCEPTED' | 'OFFER_DECLINED' | 'PAYMENT_LINK';

export interface ChatMessage {
  senderId: number;
  recipientId: number;
  articleId: number;
  content: string;
  timestamp?: string;
  type: ChatMessageType;
  offerAmount?: number;
  stripeUrl?: string;
}

@Injectable({ providedIn: 'root' })
export class ChatService {
  private stompClient: Client | null = null;
  private connected = false;

  connect(userId: number, articleId: number, onMessage: (msg: ChatMessage) => void, onConnect?: () => void): void {
    if (this.connected) return;

    this.stompClient = new Client({
      webSocketFactory: () => new SockJS(`${environment.backendUrl}/chat-websocket`),
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000
    });

    this.stompClient.onConnect = () => {
      this.connected = true;
      const topic = `/topic/chat/${userId}/${articleId}`;
      this.stompClient!.subscribe(topic, (message: IMessage) => {
        const msg: ChatMessage = JSON.parse(message.body);
        onMessage(msg);
      });

      if (onConnect) onConnect();
    };

    this.stompClient.activate();
  }

  sendMessage(msg: ChatMessage): void {
    if (this.stompClient?.connected) {
      this.stompClient.publish({
        destination: '/app/chat.send',
        body: JSON.stringify(msg)
      });
    }
  }

  disconnect(): void {
    this.stompClient?.deactivate();
    this.connected = false;
  }
}
