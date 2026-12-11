// components/PaymentModal.tsx — Pluggable Payment Gateway Checkout Modal

'use client';

import React, { useEffect, useState } from 'react';
import { X, ShieldCheck, Smartphone, CreditCard, Building2, Lock, RefreshCw } from 'lucide-react';
import { fetchPaymentGatewaysApi } from '../lib/api';

interface GatewayOption {
  id: string;
  name: string;
}

interface PaymentModalProps {
  isOpen: boolean;
  onClose: () => void;
  movieTitle: string;
  cinemaName: string;
  showTime: string;
  seats: string[];
  totalAmount: number;
  isProcessing: boolean;
  onPay: (selection: { gateway: string; paymentMethod: string }) => Promise<void>;
}

export default function PaymentModal({
  isOpen,
  onClose,
  movieTitle,
  cinemaName,
  showTime,
  seats,
  totalAmount,
  isProcessing,
  onPay,
}: PaymentModalProps) {
  const [gateways, setGateways] = useState<GatewayOption[]>([
    { id: 'RAZORPAY', name: 'Razorpay (UPI / Cards / NetBanking)' },
    { id: 'STRIPE', name: 'Stripe (Cards / Wallets)' },
  ]);
  const [selectedGateway, setSelectedGateway] = useState('RAZORPAY');
  const [methodTab, setMethodTab] = useState<'UPI' | 'CARD' | 'NETBANKING'>('UPI');
  const [upiId, setUpiId] = useState('ritesh@okaxis');
  const [cardNumber, setCardNumber] = useState('4242 •••• •••• 4242');
  const [cardExpiry, setCardExpiry] = useState('12/28');
  const [cardCvv, setCardCvv] = useState('•••');
  const [bankName, setBankName] = useState('HDFC Bank');

  useEffect(() => {
    if (!isOpen) return;
    fetchPaymentGatewaysApi()
      .then((list) => {
        if (list.length > 0) {
          setGateways(list);
          if (!list.some((g) => g.id === selectedGateway)) {
            setSelectedGateway(list[0].id);
          }
        }
      })
      .catch(() => {
        // Keep default fallback list
      });
  }, [isOpen, selectedGateway]);

  if (!isOpen) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const methodLabel =
      methodTab === 'UPI'
        ? `UPI (${upiId || 'Instant UPI'})`
        : methodTab === 'CARD'
        ? 'Credit / Debit Card'
        : `NetBanking (${bankName})`;

    await onPay({
      gateway: selectedGateway,
      paymentMethod: methodLabel,
    });
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-black/75 backdrop-blur-md flex items-center justify-center p-4"
      onClick={isProcessing ? undefined : onClose}
    >
      <div
        className="w-full max-w-lg rounded-3xl bg-white dark:bg-[#0e1118] border border-slate-200 dark:border-zinc-800 shadow-2xl overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Top Bar */}
        <div className="px-6 py-4 border-b border-slate-200 dark:border-zinc-800 flex items-center justify-between bg-slate-50 dark:bg-zinc-900/60">
          <div className="flex items-center gap-2.5">
            <div className="h-9 w-9 rounded-xl bg-emerald-500/10 border border-emerald-500/30 flex items-center justify-center text-emerald-600 dark:text-emerald-400">
              <ShieldCheck className="h-5 w-5" />
            </div>
            <div>
              <h3 className="text-sm font-bold text-slate-900 dark:text-white">Complete Payment</h3>
              <p className="text-[11px] text-slate-500 dark:text-zinc-400">256-bit Encrypted Checkout</p>
            </div>
          </div>
          <button
            type="button"
            disabled={isProcessing}
            onClick={onClose}
            className="p-1.5 rounded-lg text-slate-400 hover:text-slate-700 dark:hover:text-zinc-200 hover:bg-slate-200/60 dark:hover:bg-zinc-800 disabled:opacity-40 cursor-pointer"
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="p-6 space-y-4">
          {/* Booking Summary Card */}
          <div className="p-3.5 rounded-2xl bg-slate-50 dark:bg-zinc-900/70 border border-slate-200 dark:border-zinc-800 flex items-center justify-between gap-3">
            <div className="text-xs space-y-0.5">
              <p className="font-bold text-slate-900 dark:text-white text-sm">{movieTitle}</p>
              <p className="text-slate-500 dark:text-zinc-400">
                {cinemaName} &bull; {showTime}
              </p>
              <p className="text-rose-600 dark:text-rose-400 font-semibold">
                Seats: {seats.join(', ')} ({seats.length})
              </p>
            </div>
            <div className="text-right shrink-0">
              <span className="text-[10px] uppercase text-slate-400 dark:text-zinc-500 block">Payable</span>
              <span className="text-xl font-black text-slate-900 dark:text-white">₹{totalAmount}</span>
            </div>
          </div>

          {/* Pluggable Gateway Selector */}
          <div>
            <label className="block text-[11px] font-semibold text-slate-600 dark:text-zinc-400 uppercase tracking-wider mb-1.5">
              Payment Gateway Provider
            </label>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
              {gateways.map((gw) => (
                <button
                  key={gw.id}
                  type="button"
                  onClick={() => setSelectedGateway(gw.id)}
                  className={`px-3 py-2.5 rounded-xl border text-left text-xs font-semibold transition-all cursor-pointer ${
                    selectedGateway === gw.id
                      ? 'border-rose-500 bg-rose-500/10 text-rose-600 dark:text-rose-400'
                      : 'border-slate-200 dark:border-zinc-800 text-slate-700 dark:text-zinc-300 hover:border-slate-300 dark:hover:border-zinc-700'
                  }`}
                >
                  {gw.name}
                </button>
              ))}
            </div>
          </div>

          {/* Payment Method Tabs */}
          <div className="grid grid-cols-3 gap-1.5 p-1 rounded-xl bg-slate-100 dark:bg-zinc-900 border border-slate-200 dark:border-zinc-800">
            {[
              { id: 'UPI' as const, label: 'UPI / QR', icon: Smartphone },
              { id: 'CARD' as const, label: 'Card', icon: CreditCard },
              { id: 'NETBANKING' as const, label: 'NetBanking', icon: Building2 },
            ].map((tab) => {
              const Icon = tab.icon;
              return (
                <button
                  key={tab.id}
                  type="button"
                  onClick={() => setMethodTab(tab.id)}
                  className={`py-2 rounded-lg text-xs font-semibold flex items-center justify-center gap-1.5 transition-all cursor-pointer ${
                    methodTab === tab.id
                      ? 'bg-white dark:bg-zinc-800 text-slate-900 dark:text-white shadow-sm'
                      : 'text-slate-500 dark:text-zinc-400 hover:text-slate-800 dark:hover:text-zinc-200'
                  }`}
                >
                  <Icon className="h-3.5 w-3.5" />
                  <span>{tab.label}</span>
                </button>
              );
            })}
          </div>

          {/* Method Inputs */}
          {methodTab === 'UPI' && (
            <div className="space-y-2">
              <label className="block text-xs font-medium text-slate-600 dark:text-zinc-400">
                Enter UPI ID (GPay, PhonePe, Paytm)
              </label>
              <input
                type="text"
                required
                value={upiId}
                onChange={(e) => setUpiId(e.target.value)}
                placeholder="yourname@okaxis"
                className="w-full px-3.5 py-2.5 rounded-xl text-xs bg-slate-50 dark:bg-zinc-900 border border-slate-200 dark:border-zinc-800 text-slate-900 dark:text-white focus:outline-none focus:border-rose-500"
              />
            </div>
          )}

          {methodTab === 'CARD' && (
            <div className="space-y-2.5">
              <input
                type="text"
                required
                value={cardNumber}
                onChange={(e) => setCardNumber(e.target.value)}
                placeholder="Card Number"
                className="w-full px-3.5 py-2.5 rounded-xl text-xs bg-slate-50 dark:bg-zinc-900 border border-slate-200 dark:border-zinc-800 text-slate-900 dark:text-white focus:outline-none focus:border-rose-500"
              />
              <div className="grid grid-cols-2 gap-2.5">
                <input
                  type="text"
                  required
                  value={cardExpiry}
                  onChange={(e) => setCardExpiry(e.target.value)}
                  placeholder="MM/YY"
                  className="w-full px-3.5 py-2.5 rounded-xl text-xs bg-slate-50 dark:bg-zinc-900 border border-slate-200 dark:border-zinc-800 text-slate-900 dark:text-white focus:outline-none focus:border-rose-500"
                />
                <input
                  type="password"
                  required
                  value={cardCvv}
                  onChange={(e) => setCardCvv(e.target.value)}
                  placeholder="CVV"
                  className="w-full px-3.5 py-2.5 rounded-xl text-xs bg-slate-50 dark:bg-zinc-900 border border-slate-200 dark:border-zinc-800 text-slate-900 dark:text-white focus:outline-none focus:border-rose-500"
                />
              </div>
            </div>
          )}

          {methodTab === 'NETBANKING' && (
            <div className="grid grid-cols-2 gap-2">
              {['HDFC Bank', 'ICICI Bank', 'State Bank of India', 'Axis Bank'].map((bank) => (
                <button
                  key={bank}
                  type="button"
                  onClick={() => setBankName(bank)}
                  className={`px-3 py-2 rounded-xl text-xs font-medium border text-left transition-all cursor-pointer ${
                    bankName === bank
                      ? 'border-rose-500 bg-rose-500/10 text-rose-600 dark:text-rose-400'
                      : 'border-slate-200 dark:border-zinc-800 text-slate-700 dark:text-zinc-300'
                  }`}
                >
                  {bank}
                </button>
              ))}
            </div>
          )}

          <button
            type="submit"
            disabled={isProcessing}
            className="w-full py-3.5 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-xs uppercase tracking-wider flex items-center justify-center gap-2 shadow-lg shadow-emerald-600/30 transition-all active:scale-98 disabled:opacity-60 cursor-pointer"
          >
            {isProcessing ? (
              <>
                <RefreshCw className="h-4 w-4 animate-spin" />
                <span>Processing via {selectedGateway}...</span>
              </>
            ) : (
              <>
                <Lock className="h-4 w-4" />
                <span>Pay ₹{totalAmount} Securely</span>
              </>
            )}
          </button>
        </form>
      </div>
    </div>
  );
}
