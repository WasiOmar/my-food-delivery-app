import axios from 'axios';
import { parseStringPromise } from 'xml2js';

const NAMESPACE = 'http://fooddelivery.example.com/';

export const soapClient = {
  async request(endpoint, action, params = {}) {
    const body = this.buildXml(action, params);

    try {
      const response = await axios.post(
        `/${endpoint}`,
        body,
        {
          headers: {
            'Content-Type': 'text/xml;charset=UTF-8',
            'SOAPAction': `${NAMESPACE}${action}`
          },
          transformResponse: [async (data) => await this.parseXml(data, action)]
        }
      );
      return response.data;
    } catch (error) {
      console.error('SOAP Request Failed:', error.response?.data || error.message);
      throw error;
    }
  },

  buildXml(action, params) {
    const paramsXml = Object.entries(params)
      .map(([key, value]) => {
        if (value === null || value === undefined) return '';
        if (Array.isArray(value)) {
          // For arrays, produce repeated elements
          return value.map(item => {
            if (typeof item === 'object' && item !== null) {
              return `<${key}>${this.objectToXml(item)}</${key}>`;
            }
            return `<${key}>${item}</${key}>`;
          }).join('');
        }
        if (typeof value === 'object') {
          // Wrap nested object with its key
          const inner = this.objectToXml(value);
          return `<${key}>${inner}</${key}>`;
        }
        return `<${key}>${value}</${key}>`;
      })
      .join('');

    return `<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:food="${NAMESPACE}">
   <soapenv:Header/>
   <soapenv:Body>
      <food:${action}>
        ${paramsXml}
      </food:${action}>
   </soapenv:Body>
</soapenv:Envelope>`;
  },

  objectToXml(obj) {
    return Object.entries(obj)
      .map(([key, value]) => {
        if (value === null || value === undefined) return '';
        if (Array.isArray(value)) {
          return value.map(item => {
            if (typeof item === 'object' && item !== null) {
              return `<${key}>${this.objectToXml(item)}</${key}>`;
            }
            return `<${key}>${item}</${key}>`;
          }).join('');
        }
        if (typeof value === 'object') {
          return `<${key}>${this.objectToXml(value)}</${key}>`;
        }
        return `<${key}>${value}</${key}>`;
      })
      .join('');
  },

  async parseXml(xmlString, action) {
    try {
      const result = await parseStringPromise(xmlString, { explicitArray: false });

      // Find envelope (any key containing 'Envelope')
      const envelopeKey = Object.keys(result).find(k => k.includes('Envelope'));
      if (!envelopeKey) throw new Error('No SOAP envelope');
      const envelope = result[envelopeKey];

      // Find body (any key containing 'Body')
      const bodyKey = Object.keys(envelope).find(k => k.includes('Body'));
      if (!bodyKey) throw new Error('No SOAP body');
      const body = envelope[bodyKey];

      // Find response element
      const responseKey = Object.keys(body).find(key => key.includes(action + 'Response'));
      const responseElement = responseKey ? body[responseKey] : body;

      if (!responseElement) throw new Error('No response element');

      // Get <return> child - handle possible namespace prefixes
      const returnKey = Object.keys(responseElement).find(k => {
        const keyLower = k.toLowerCase();
        return keyLower === 'return' || keyLower.includes('return');
      });
      const returnValue = returnKey ? responseElement[returnKey] : undefined;
      if (returnValue === undefined) {
        // No return element - could be a fault or empty response
        return null;
      }

      // Helper to unwrap a single object (e.g., { user: {...} } -> {...})
      const unwrap = (obj) => {
        if (obj && typeof obj === 'object' && !Array.isArray(obj)) {
          const keys = Object.keys(obj);
          if (keys.length === 1) {
            const inner = obj[keys[0]];
            // If inner is a plain object (not just _text wrapper), return it
            if (inner && typeof inner === 'object' && !Array.isArray(inner) && !('_text' in inner && Object.keys(inner).length === 1)) {
              return inner;
            }
          }
        }
        return obj;
      };

      // Process the return value: unwrap, then convert primitives
      let processed;
      if (Array.isArray(returnValue)) {
        processed = returnValue.map(item => unwrap(item));
      } else if (returnValue && typeof returnValue === 'object' && '_text' in returnValue && Object.keys(returnValue).length === 1) {
        processed = returnValue._text;
      } else {
        processed = unwrap(returnValue);
      }

      // Convert any remaining _text wrappers to actual primitives
      const convertPrimitives = (value) => {
        if (value && typeof value === 'object' && !Array.isArray(value)) {
          // Check if it's a text wrapper (xml2js uses _text or _)
          const keys = Object.keys(value);
          if (keys.length === 1 && (keys[0] === '_text' || keys[0] === '_')) {
            const text = value._text || value._;
            // Try number
            const num = Number(text);
            if (!isNaN(num) && text.trim() !== '' && text !== null) {
              return num;
            }
            // Boolean
            if (text === 'true') return true;
            if (text === 'false') return false;
            return text;
          } else {
            // Recursively convert object properties
            const result = {};
            for (const [k, v] of Object.entries(value)) {
              result[k] = convertPrimitives(v);
            }
            return result;
          }
        } else if (Array.isArray(value)) {
          return value.map(item => convertPrimitives(item));
        }
        return value;
      };

      return convertPrimitives(processed);
    } catch (error) {
      console.error('XML Parse Error:', error);
      throw error;
    }
  }
};
