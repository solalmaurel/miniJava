/**
 * 
 */
package fr.n7.stl.minic.ast.type;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import fr.n7.stl.minic.ast.SemanticsUndefinedException;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;

/**
 * Implementation of the Abstract Syntax Tree node for a function type.
 * @author Marc Pantel
 *
 */
public class FunctionType implements Type {

	private Type result;
	private List<Type> parameters;

	public FunctionType(Type _result, Iterable<Type> _parameters) {
		this.result = _result;
		this.parameters = new LinkedList<Type>();
		for (Type _type : _parameters) {
			this.parameters.add(_type);
		}
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Type#equalsTo(fr.n7.stl.block.ast.Type)
	 */
	@Override
	public boolean equalsTo(Type _other) {
		if (!(_other instanceof FunctionType)) return false;

		FunctionType other = (FunctionType) _other;

		if (!this.result.equalsTo(other.result)) return false;
		if (this.parameters.size() != other.parameters.size()) return false;

		for (int i = 0; i < this.parameters.size(); i++) {
			if (!this.parameters.get(i).equalsTo(other.parameters.get(i))) return false;
		}
		return true;
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Type#compatibleWith(fr.n7.stl.block.ast.Type)
	 */
	@Override
	public boolean compatibleWith(Type _other) {
		return this.equalsTo(_other);
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Type#merge(fr.n7.stl.block.ast.Type)
	 */
	@Override
	public Type merge(Type _other) {
		if (!(_other instanceof FunctionType)) return AtomicType.ErrorType;

		FunctionType other = (FunctionType) _other;

		if (this.parameters.size() != other.parameters.size()) return AtomicType.ErrorType;

		List<Type> mergedParams = new LinkedList<>();
		for (int i = 0; i < this.parameters.size(); i++) {
			Type merged = this.parameters.get(i).merge(other.parameters.get(i));
			if (merged.equals(AtomicType.ErrorType)) return AtomicType.ErrorType;
			mergedParams.add(merged);
		}

		Type mergedReturn = this.result.merge(other.result);
		if (mergedReturn.equals(AtomicType.ErrorType)) return AtomicType.ErrorType;

		return new FunctionType(mergedReturn, mergedParams);
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Type#length(int)
	 */
	@Override
	public int length() {
		return 0;
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		String _result = "(";
		Iterator<Type> _iter = this.parameters.iterator();
		if (_iter.hasNext()) {
			_result += _iter.next();
			while (_iter.hasNext()) {
				_result += " ," + _iter.next();
			}
		}
		return _result + ") -> " + this.result;
	}
	
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.type.Type#resolve(fr.n7.stl.block.ast.scope.Scope)
	 */
	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		boolean ok = this.result.completeResolve(_scope);
		for (Type t : this.parameters) {
			ok = ok && t.completeResolve(_scope);
		}
		return ok;
	}

}