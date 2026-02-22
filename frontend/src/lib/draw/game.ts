import axios from 'axios';
import { API_URL } from '../config.js';

export type Tool = 'pencil' | 'rect' | 'circle';

type RectShape   = { type: 'rect';   x: number; y: number; width: number; height: number };
type CircleShape = { type: 'circle'; centerX: number; centerY: number; radius: number };
type PencilShape = { type: 'pencil'; points: { x: number; y: number }[] };
export type Shape = RectShape | CircleShape | PencilShape;

export interface SocketLike {
  send: (data: string) => void;
  onmessage: ((event: { data: string }) => void) | null;
}

export class Game {
  private canvas: HTMLCanvasElement;
  private ctx: CanvasRenderingContext2D;
  private shapes: Shape[] = [];
  private roomId: string;
  private clicked = false;
  private startX = 0;
  private startY = 0;
  private tool: Tool = 'rect';
  private pencilPoints: { x: number; y: number }[] = [];
  socket: SocketLike;

  constructor(canvas: HTMLCanvasElement, roomId: string, socket: SocketLike) {
    this.canvas = canvas;
    this.ctx = canvas.getContext('2d')!;
    this.roomId = roomId;
    this.socket = socket;
    this.loadShapes();
    this.bindSocketMessages();
    this.bindMouse();
  }

  setTool(tool: Tool) { this.tool = tool; }

  clearCanvas(broadcast = false) {
    this.shapes = [];
    this.redraw();
    if (broadcast) {
      this.socket.send(JSON.stringify({ type: 'clear', roomId: this.roomId }));
    }
  }

  destroy() {
    this.canvas.removeEventListener('mousedown', this.onDown);
    this.canvas.removeEventListener('mouseup',   this.onUp);
    this.canvas.removeEventListener('mousemove', this.onMove);
  }

  // ── Private ──────────────────────────────────────────────

  private async loadShapes() {
    try {
      const token = JSON.parse(localStorage.getItem('auth_user') ?? '{}')?.token;
      const res = await axios.get(`${API_URL}/api/chat/${this.roomId}`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      this.shapes = (res.data.message ?? []).map((m: { message: string }) => {
        const d = JSON.parse(m.message);
        return d.shape as Shape;
      }).filter(Boolean);
      this.redraw();
    } catch {
      // No shapes yet
    }
  }

  private bindSocketMessages() {
    this.socket.onmessage = (event) => {
      const msg = JSON.parse(event.data);
      if (msg.type === 'chat') {
        const data = JSON.parse(msg.message);
        if (data.shape) {
          this.shapes.push(data.shape);
          this.redraw();
        }
      } else if (msg.type === 'clear') {
        this.shapes = [];
        this.redraw();
      }
    };
  }

  private redraw() {
    const { width, height } = this.canvas;
    this.ctx.clearRect(0, 0, width, height);
    this.ctx.fillStyle = '#0d0d12';
    this.ctx.fillRect(0, 0, width, height);
    this.shapes.forEach(s => this.drawShape(s));
  }

  private drawShape(shape: Shape) {
    this.ctx.strokeStyle = '#a78bfa';
    this.ctx.lineWidth = 2;
    this.ctx.lineCap = 'round';
    this.ctx.lineJoin = 'round';

    if (shape.type === 'rect') {
      this.ctx.strokeRect(shape.x, shape.y, shape.width, shape.height);
    } else if (shape.type === 'circle') {
      this.ctx.beginPath();
      this.ctx.arc(shape.centerX, shape.centerY, Math.abs(shape.radius), 0, Math.PI * 2);
      this.ctx.stroke();
      this.ctx.closePath();
    } else if (shape.type === 'pencil' && shape.points.length > 1) {
      const p0 = shape.points[0]!;
      this.ctx.beginPath();
      this.ctx.moveTo(p0.x, p0.y);
      shape.points.slice(1).forEach(p => this.ctx.lineTo(p.x, p.y));
      this.ctx.stroke();
      this.ctx.closePath();
    }
  }

  private emit(shape: Shape) {
    this.socket.send(JSON.stringify({
      type: 'chat',
      message: JSON.stringify({ shape }),
      roomId: this.roomId
    }));
  }

  private getPos(e: MouseEvent) {
    const rect = this.canvas.getBoundingClientRect();
    return { x: e.clientX - rect.left, y: e.clientY - rect.top };
  }

  private onDown = (e: MouseEvent) => {
    this.clicked = true;
    const { x, y } = this.getPos(e);
    this.startX = x;
    this.startY = y;
    if (this.tool === 'pencil') this.pencilPoints = [{ x, y }];
  };

  private onUp = (e: MouseEvent) => {
    if (!this.clicked) return;
    this.clicked = false;
    const { x, y } = this.getPos(e);
    const w = x - this.startX;
    const h = y - this.startY;
    let shape: Shape | null = null;

    if (this.tool === 'rect') {
      shape = { type: 'rect', x: this.startX, y: this.startY, width: w, height: h };
    } else if (this.tool === 'circle') {
      const radius = Math.max(Math.abs(w), Math.abs(h)) / 2;
      shape = {
        type: 'circle',
        radius,
        centerX: this.startX + (w >= 0 ? radius : -radius),
        centerY: this.startY + (h >= 0 ? radius : -radius)
      };
    } else if (this.tool === 'pencil' && this.pencilPoints.length > 1) {
      shape = { type: 'pencil', points: [...this.pencilPoints] };
    }

    if (shape) {
      this.shapes.push(shape);
      this.emit(shape);
    }
    this.pencilPoints = [];
  };

  private onMove = (e: MouseEvent) => {
    if (!this.clicked) return;
    const { x, y } = this.getPos(e);
    const w = x - this.startX;
    const h = y - this.startY;
    this.redraw();
    this.ctx.strokeStyle = '#a78bfa';
    this.ctx.lineWidth = 2;
    this.ctx.lineCap = 'round';
    this.ctx.lineJoin = 'round';

    if (this.tool === 'rect') {
      this.ctx.strokeRect(this.startX, this.startY, w, h);
    } else if (this.tool === 'circle') {
      const radius = Math.max(Math.abs(w), Math.abs(h)) / 2;
      const cx = this.startX + (w >= 0 ? radius : -radius);
      const cy = this.startY + (h >= 0 ? radius : -radius);
      this.ctx.beginPath();
      this.ctx.arc(cx, cy, Math.abs(radius), 0, Math.PI * 2);
      this.ctx.stroke();
      this.ctx.closePath();
    } else if (this.tool === 'pencil') {
      this.pencilPoints.push({ x, y });
      if (this.pencilPoints.length > 1) {
        const p0 = this.pencilPoints[0]!;
        this.ctx.beginPath();
        this.ctx.moveTo(p0.x, p0.y);
        this.pencilPoints.slice(1).forEach(p => this.ctx.lineTo(p.x, p.y));
        this.ctx.stroke();
        this.ctx.closePath();
      }
    }
  };

  private bindMouse() {
    this.canvas.addEventListener('mousedown', this.onDown);
    this.canvas.addEventListener('mouseup',   this.onUp);
    this.canvas.addEventListener('mousemove', this.onMove);
  }
}