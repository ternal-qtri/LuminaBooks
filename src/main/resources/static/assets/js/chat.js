/**
 * Chat hỗ trợ realtime (STOMP over WebSocket), dùng chung cho trang khách và trang admin.
 * Trang cần có: #chatApp (data-mode="customer|staff", data-room-id), #chatMessages, #chatForm, #chatInput.
 */
(function () {
  const app = document.getElementById('chatApp');
  if (!app) return;

  const mode = app.dataset.mode;
  const roomId = app.dataset.roomId ? Number(app.dataset.roomId) : null;
  const messageList = document.getElementById('chatMessages');
  const form = document.getElementById('chatForm');
  const input = document.getElementById('chatInput');
  const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;
  const csrfToken = document.querySelector('meta[name="_csrf"]').content;

  const scrollToBottom = () => { messageList.scrollTop = messageList.scrollHeight; };

  /** Tạo bong bóng tin nhắn giống hệt phần Thymeleaf render sẵn (dùng textContent để chống XSS). */
  function appendMessage(msg) {
    const mine = (mode === 'staff') === msg.fromStaff;

    const row = document.createElement('div');
    row.className = 'd-flex ' + (mine ? 'justify-content-end' : 'justify-content-start');

    const bubble = document.createElement('div');
    bubble.className = 'chat-bubble ' + (mine ? 'chat-bubble-mine' : 'chat-bubble-other');

    if (!mine) {
      const name = document.createElement('div');
      name.className = 'small fw-bold mb-1';
      name.textContent = msg.senderName;
      bubble.append(name);
    }
    const text = document.createElement('p');
    text.className = 'mb-1';
    text.textContent = msg.message;
    const time = document.createElement('span');
    time.className = 'chat-time';
    time.textContent = msg.time;
    bubble.append(text, time);

    row.append(bubble);
    messageList.querySelector('.chat-empty')?.remove();
    messageList.append(row);
    scrollToBottom();
  }

  /** Admin: báo có tin mới ở phòng khác đang không mở. */
  function markRoomUnread(id) {
    const item = document.querySelector(`[data-room="${id}"]`);
    if (item) {
      item.querySelector('.chat-unread').classList.remove('d-none');
    } else {
      location.reload(); // shortcut: khách mới nhắn lần đầu -> tải lại để thấy phòng mới trong danh sách
    }
  }

  const client = new StompJs.Client({
    brokerURL: (location.protocol === 'https:' ? 'wss://' : 'ws://') + location.host + '/ws',
    connectHeaders: { [csrfHeader]: csrfToken },
    reconnectDelay: 5000
  });

  client.onConnect = () => {
    const destination = mode === 'staff' ? '/topic/admin/chat' : '/user/queue/chat';
    client.subscribe(destination, frame => {
      const msg = JSON.parse(frame.body);
      if (mode === 'customer' || msg.roomId === roomId) {
        appendMessage(msg);
      } else {
        markRoomUnread(msg.roomId);
      }
    });
  };
  client.onStompError = frame => console.error('Lỗi chat:', frame.headers.message);
  client.activate();

  if (form) {
    form.addEventListener('submit', event => {
      event.preventDefault();
      const message = input.value.trim();
      if (!message || !client.connected) return;
      client.publish({ destination: '/app/chat.send', body: JSON.stringify({ roomId, message }) });
      input.value = '';
      input.focus();
    });

    // Enter để gửi, Shift + Enter để xuống dòng
    input.addEventListener('keydown', event => {
      if (event.key === 'Enter' && !event.shiftKey) {
        event.preventDefault();
        form.requestSubmit();
      }
    });
  }

  scrollToBottom();
})();
